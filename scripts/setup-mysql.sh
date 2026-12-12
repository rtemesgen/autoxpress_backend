#!/usr/bin/env bash
# Run from your terminal: bash scripts/setup-mysql.sh [--sample]
set -euo pipefail
cd "$(dirname "$0")/.."

if [[ $# -gt 1 || ( $# -eq 1 && $1 != --sample ) ]]; then
    echo 'Usage: bash scripts/setup-mysql.sh [--sample]' >&2
    exit 1
fi
[[ -f .env ]] || { echo 'Create .env using .env.example first.' >&2; exit 1; }
db_url='' db_user='' db_password=''
while IFS='=' read -r key value; do
    case "$key" in
        AUTOXPRESS_DB_URL) db_url=$value ;;
        AUTOXPRESS_DB_USER) db_user=$value ;;
        AUTOXPRESS_DB_PASSWORD) db_password=$value ;;
    esac
done < .env

# This helper deliberately targets only the local demo database/account.
[[ $db_url == 'jdbc:mysql://127.0.0.1:3306/autoxpress' && $db_user == autoxpress_app ]] || {
    echo 'This helper expects local port 3306, database autoxpress and user autoxpress_app.' >&2; exit 1;
}
[[ $db_password =~ ^[A-Za-z0-9_-]{16,128}$ && $db_password != replace-with-your-database-password ]] || {
    echo 'Use a 16–128 character password containing only letters, digits, underscores or hyphens in .env.' >&2; exit 1;
}
chmod 600 .env
sudo systemctl start mysql
admin() { sudo mysql --batch --skip-column-names "$@"; }
app() { MYSQL_PWD="$db_password" mysql --protocol=TCP -h 127.0.0.1 -P 3306 -u "$db_user" "$@"; }

existing=$(admin -e "SELECT COUNT(*) FROM mysql.user WHERE User='autoxpress_app' AND Host='localhost'")
if [[ $existing != 0 ]] && ! app -e 'SELECT 1' >/dev/null 2>&1; then
    echo 'autoxpress_app already exists with different credentials. Update .env to match; its password was not changed.' >&2
    exit 1
fi
admin -e 'CREATE DATABASE IF NOT EXISTS autoxpress CHARACTER SET utf8mb4'
if [[ $existing == 0 ]]; then
    # Feed SQL over stdin so the password is not placed in command-line arguments.
    printf "CREATE USER 'autoxpress_app'@'localhost' IDENTIFIED BY '%s';\n" "$db_password" | admin
fi
admin -e "GRANT SELECT, INSERT, UPDATE ON autoxpress.* TO 'autoxpress_app'@'localhost'"

tables=$(admin -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='autoxpress'")
if [[ $tables == 0 ]]; then
    admin autoxpress < sql/schema.sql
    if [[ ${1:-} == --sample ]]; then admin autoxpress < sql/sample-data.sql; fi
else
    required=$(admin -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='autoxpress' AND table_name IN ('supplier','product','stock_batch','customer','clinic_job','sale','sale_item','payment','stock_available','sale_balance')")
    [[ $required == 10 ]] || { echo 'Existing database has an incomplete schema. No tables were overwritten.' >&2; exit 1; }
    echo 'Existing tables preserved; sample data was not reloaded.'
fi
app autoxpress -e 'SELECT COUNT(*) AS stock_batches FROM stock_available; SELECT COUNT(*) AS sales FROM sale_balance;'
echo 'MySQL setup complete. The application can now use .env.'

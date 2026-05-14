@echo off
chcp 65001 >nul
cd /d c:\Users\Liu\Desktop\chuanchuan_note\MyAccountApp

setlocal enabledelayedexpansion

echo 📖 读取 CSV 文件并生成 SQL...

set ADB=C:\Users\Liu\AppData\Local\Android\Sdk\platform-tools\adb.exe
set CSV=MyAccountApp_Export_20260425_091353.csv

REM 使用 Python 一行命令处理 CSV 并直接执行 SQL
python -c "
import csv
import subprocess
from datetime import datetime

csv_file = 'MyAccountApp_Export_20260425_091353.csv'
adb_path = r'C:\Users\Liu\AppData\Local\Android\Sdk\platform-tools\adb.exe'

print('📖 读取 CSV 文件...')
expense_data = []

try:
    with open(csv_file, 'r', encoding='utf-8') as f:
        reader = csv.DictReader(f)
        for i, row in enumerate(reader, 1):
            try:
                exp_id = row['交易ID'].strip().strip('\"')
                date_str = row['日期'].strip().strip('\"')
                category = row['分类'].strip().strip('\"')
                note = row['说明'].strip().strip('\"')
                amount = float(row['金额'].strip().strip('\"'))
                source = row['支付方式'].strip().strip('\"')
                
                dt = datetime.strptime(date_str, '%Y-%m-%d %H:%M')
                timestamp = int(dt.timestamp() * 1000)
                
                expense_data.append((exp_id, timestamp, category, note, amount, source))
            except Exception as e:
                print(f'⚠️  行 {i} 错误: {e}')
except Exception as e:
    print(f'❌ 读取 CSV 失败: {e}')
    exit(1)

print(f'✅ 解析 {len(expense_data)} 条记录')

if len(expense_data) == 0:
    print('❌ 没有找到任何记录')
    exit(1)

# 一条一条插入（避免语句过长）
print('🔄 导入数据到数据库...')
success_count = 0
for idx, exp in enumerate(expense_data, 1):
    note_esc = exp[3].replace(\"'\", \"''\")
    cat_esc = exp[2].replace(\"'\", \"''\")
    src_esc = exp[5].replace(\"'\", \"''\")
    
    sql = f\"INSERT INTO EXPENSE (id, timestamp, category, note, amount, source) VALUES ('{exp[0]}', {exp[1]}, '{cat_esc}', '{note_esc}', {exp[4]}, '{src_esc}');\"
    
    cmd = f'\"{adb_path}\" shell \"run-as com.example.myaccountapp.android.dev sqlite3 databases/app.db \\\"{sql}\\\"\"'
    result = subprocess.run(cmd, shell=True, capture_output=True)
    
    if result.returncode == 0:
        success_count += 1
        if idx % 50 == 0:
            print(f'  已插入 {idx}/{len(expense_data)} 条...')
    else:
        print(f'⚠️  行 {idx} 插入失败: {result.stderr.decode(\"utf-8\", errors=\"ignore\")}')

print(f'✅ 成功插入 {success_count}/{len(expense_data)} 条记录')

# 验证
print('🔍 验证导入结果...')
verify_cmd = f'\"{adb_path}\" shell \"run-as com.example.myaccountapp.android.dev sqlite3 databases/app.db \\\"SELECT COUNT(*) FROM EXPENSE;\\\"\"'
result = subprocess.run(verify_cmd, shell=True, capture_output=True, text=True)
print(f'📊 数据库中现在有: {result.stdout.strip()} 条记录')

print('')
print('✅ 导入完成！请打开应用查看数据。')
"

pause

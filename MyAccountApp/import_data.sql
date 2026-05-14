-- MyAccountApp 数据导入脚本
-- 从 MyAccountApp_Export_20260425_091353.csv 导入数据

-- 检查表是否存在
.tables

-- 设置模式为 CSV
.mode csv
.separator ","

-- 导入 CSV 数据
-- 假设 EXPENSE 表结构为：id, timestamp, category, note, amount, source
-- 注意：timestamp 应该是 UNIX 毫秒时间戳

-- 示例插入语句（需要手动处理 CSV 格式）
-- 由于 CSV 中日期格式为 "yyyy-MM-dd HH:mm"，需要转换为时间戳

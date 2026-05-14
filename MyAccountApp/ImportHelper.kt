import java.io.File

// 模拟导入函数
fun main() {
    val csvPath = "/storage/emulated/0/Documents/MyAccountApp_Export_20260425_091353.csv"
    val file = File(csvPath)
    
    if (!file.exists()) {
        println("❌ 文件不存在: $csvPath")
        return
    }
    
    println("📥 开始导入: ${file.name}")
    println("   大小: ${file.length() / 1024}KB")
    println("   路径: $csvPath")
    println()
    
    val content = file.readText(Charsets.UTF_8)
    val lines = content.split("\n")
    
    println("📊 文件统计：")
    println("   总行数: ${lines.size}")
    println("   数据行: ${lines.size - 1}")
    println()
    
    var validCount = 0
    var errorCount = 0
    
    lines.drop(1).forEach { line ->
        if (line.isNotBlank()) {
            try {
                val parts = line.split(",").map { it.trim().trimStart('"').trimEnd('"') }
                if (parts.size >= 6) {
                    println("✅ 行 #${validCount + 1}: ID=${parts[0]}, 分类=${parts[2]}, 金额=${parts[4]}")
                    validCount++
                } else {
                    errorCount++
                }
            } catch (e: Exception) {
                errorCount++
                println("❌ 解析错误: ${e.message}")
            }
        }
    }
    
    println()
    println("✅ 导入结果：")
    println("   成功: $validCount 条")
    println("   失败: $errorCount 条")
    println()
    println("💾 这些数据现在应该被导入到应用数据库中")
}

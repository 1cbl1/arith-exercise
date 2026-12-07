# 四则运算练习题生成器（软件构造 实验二）

- 学号：542413320401
- 姓名：蔡保琳
- 专业班级：工软·2404
- 课程：软件构造
- 实验日期：2026.12.07

## 功能

1. 支持纯加法、纯减法、纯乘法、纯除法、四则混合、随机题型六种题型。
2. 参与运算的数、每一步的中间结果和最终答案都限制在 1~99 的正整数，除法保证整除。
3. 题量（1~500）、每行列数（1~10）、每道题的操作数个数（2 或 3）都可设定。
4. 结果可保存为 CSV 文件（UTF-8 带 BOM，Excel 直接打开不乱码）。
5. 核心逻辑用 JUnit 4 做了单元测试，共 8 个用例。

## 目录结构

```
src/arith/     主程序（Operator、Problem、ProblemBuilder、ExerciseGenerator、CsvWriter、AppFrame、Main）
test/arith/    单元测试（ProblemBuilderTest、CsvWriterTest）
```

## 编译与运行

```bash
javac -encoding UTF-8 -d bin src/arith/*.java
java -cp bin arith.Main
```

启动后选择题型、数字个数、题量和每行列数，点「生成题目」即可；点「保存为 CSV」导出文件。

## 运行单元测试

把 `junit-4.13.2.jar` 和 `hamcrest-core-1.3.jar`（可从 Maven 中央仓库下载）放到 `lib/` 目录：

```bash
javac -encoding UTF-8 -cp "bin;lib/junit-4.13.2.jar;lib/hamcrest-core-1.3.jar" -d testbin test/arith/*.java
java -cp "testbin;bin;lib/junit-4.13.2.jar;lib/hamcrest-core-1.3.jar" org.junit.runner.JUnitCore arith.ProblemBuilderTest arith.CsvWriterTest
```

Windows 下用 `;` 分隔 classpath，Linux / macOS 下换成 `:`。
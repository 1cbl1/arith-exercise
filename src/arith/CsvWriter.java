package arith;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.List;

/**
 * 把题目按“每行 N 列”写成 CSV 文件。文件用 UTF-8 并带 BOM，
 * Excel 直接双击打开中文不会乱码。
 */
public final class CsvWriter {

    private CsvWriter() {
    }

    /**
     * @param problems 题目列表
     * @param cols     每行几列
     * @param file     目标文件
     */
    public static void write(List<Problem> problems, int cols, File file)
            throws IOException {
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file), "UTF-8"));
        try {
            writer.write('\uFEFF');
            for (int i = 0; i < problems.size(); i++) {
                writer.write(i + 1 + ". " + problems.get(i).getExpression() + " =");
                boolean last = i == problems.size() - 1;
                if ((i + 1) % cols == 0 || last) {
                    writer.write("\r\n");
                } else {
                    writer.write(",");
                }
            }
        } finally {
            writer.close();
        }
    }
}

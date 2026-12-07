package arith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.Test;

/** 导出功能的单元测试：验证列数、行数和题号。 */
public class CsvWriterTest {

    private List<Problem> sample(int n) {
        ExerciseGenerator generator = new ExerciseGenerator(new Random(99L));
        return generator.generate(ExerciseGenerator.Type.MIXED, 3, n);
    }

    /** 30 道题、每行 5 列，应写出 6 行，每行 5 个算式 */
    @Test
    public void testRowsAndColumns() throws Exception {
        File file = File.createTempFile("exercise", ".csv");
        file.deleteOnExit();
        CsvWriter.write(sample(30), 5, file);

        List<String> lines = read(file);
        assertEquals(6, lines.size());
        assertEquals(5, lines.get(0).split(",").length);
        assertTrue(lines.get(0).startsWith("\uFEFF1. "));
    }

    /** 不能被列数整除时，最后一行只写剩下的题 */
    @Test
    public void testLastLineNotFull() throws Exception {
        File file = File.createTempFile("exercise", ".csv");
        file.deleteOnExit();
        CsvWriter.write(sample(7), 5, file);

        List<String> lines = read(file);
        assertEquals(2, lines.size());
        assertEquals(2, lines.get(1).split(",").length);
    }

    private List<String> read(File file) throws Exception {
        List<String> lines = new ArrayList<String>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), "UTF-8"));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } finally {
            reader.close();
        }
        return lines;
    }
}

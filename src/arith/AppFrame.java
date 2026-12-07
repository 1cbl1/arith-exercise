package arith;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** 主窗口：选择题型、题量和每行列数，生成题目并导出 CSV。 */
public class AppFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JComboBox<ExerciseGenerator.Type> typeBox =
            new JComboBox<ExerciseGenerator.Type>(ExerciseGenerator.Type.values());
    private final JComboBox<Integer> countBox =
            new JComboBox<Integer>(new Integer[]{2, 3});
    private final JTextField totalField = new JTextField("30", 4);
    private final JTextField colField = new JTextField("5", 3);
    private final JTextArea textArea = new JTextArea();
    private final JLabel statusLabel = new JLabel(" 请选择题型，输入题量后单击“生成题目”");

    private final ExerciseGenerator generator =
            new ExerciseGenerator(new java.util.Random());
    private List<Problem> problems;
    private int cols = 5;

    public AppFrame() {
        super("四则运算练习题生成器");
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 15));

        // 第一行：参数输入
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        form.add(new JLabel("题型："));
        form.add(typeBox);
        form.add(new JLabel("数字个数："));
        form.add(countBox);
        form.add(new JLabel("题量（1~500）："));
        form.add(totalField);
        form.add(new JLabel("每行列数："));
        form.add(colField);

        // 第二行：操作按钮
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        JButton generate = new JButton("生成题目");
        JButton save = new JButton("保存为 CSV");
        JButton clear = new JButton("清空");
        buttons.add(generate);
        buttons.add(save);
        buttons.add(clear);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.NORTH);
        north.add(buttons, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(textArea), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        generate.addActionListener(e -> onGenerate());
        save.addActionListener(e -> onSave());
        clear.addActionListener(e -> {
            textArea.setText("");
            statusLabel.setText(" 已清空");
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 640);
        setLocationRelativeTo(null);
    }

    /** 生成题目：先校验输入，再出题并显示。 */
    private void onGenerate() {
        int total;
        int colCount;
        try {
            total = Integer.parseInt(totalField.getText().trim());
            colCount = Integer.parseInt(colField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("题目数量和每行列数都必须是整数");
            return;
        }
        if (total < 1 || total > 500) {
            showError("题目数量应在 1~500 之间");
            return;
        }
        if (colCount < 1 || colCount > 10) {
            showError("每行列数应在 1~10 之间");
            return;
        }
        ExerciseGenerator.Type type =
                (ExerciseGenerator.Type) typeBox.getSelectedItem();
        int count = (Integer) countBox.getSelectedItem();
        long begin = System.currentTimeMillis();
        problems = generator.generate(type, count, total);
        cols = colCount;
        textArea.setText(format(problems, cols));
        textArea.setCaretPosition(0);
        long cost = System.currentTimeMillis() - begin;
        statusLabel.setText(" 已生成 " + total + " 道【" + type.getTitle()
                + "】题，每行 " + cols + " 列，用时 " + cost + " 毫秒");
    }

    /** 把题目排成 cols 列的表格文本 */
    static String format(List<Problem> list, int cols) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            String cell = (i + 1) + ". " + list.get(i).getExpression() + " =";
            sb.append(String.format("%-22s", cell));
            if ((i + 1) % cols == 0) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    /** 保存 CSV 文件 */
    private void onSave() {
        if (problems == null || problems.isEmpty()) {
            showError("请先生成题目");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("练习题.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            CsvWriter.write(problems, cols, chooser.getSelectedFile());
            statusLabel.setText(" 已保存到 " + chooser.getSelectedFile().getPath());
        } catch (Exception ex) {
            showError("保存失败：" + ex.getMessage());
        }
    }

    /** 输入非法时的统一提示：先更新状态栏，再弹窗 */
    private void showError(String message) {
        statusLabel.setText(" " + message);
        JOptionPane.showMessageDialog(this, message, "输入有误",
                JOptionPane.WARNING_MESSAGE);
    }

    /** 供演示使用：填入参数并直接生成 */
    public void applyDemo(String typeName, String total, String cols, int count) {
        for (ExerciseGenerator.Type t : ExerciseGenerator.Type.values()) {
            if (t.name().equals(typeName)) {
                typeBox.setSelectedItem(t);
            }
        }
        countBox.setSelectedItem(count);
        totalField.setText(total);
        colField.setText(cols);
        onGenerate();
    }
}

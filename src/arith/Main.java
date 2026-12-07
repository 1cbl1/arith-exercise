package arith;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** 程序入口，可用 --demo 题型 题量 列数 数字个数 直接按指定参数启动。 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // 用默认外观即可
        }
        SwingUtilities.invokeLater(() -> {
            AppFrame frame = new AppFrame();
            frame.setVisible(true);
            if (args.length >= 5 && "--demo".equals(args[0])) {
                frame.applyDemo(args[1], args[2], args[3], Integer.parseInt(args[4]));
            }
        });
    }
}

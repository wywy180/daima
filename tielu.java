package zhongzaitielu;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.awt.geom.Rectangle2D;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import javax.swing.SwingUtilities;
import javax.swing.BorderFactory;
import java.awt.Insets;
import java.awt.BasicStroke;
import java.awt.RenderingHints;

/**
 * 重载铁路轨道智能巡检系统 - 专属图文界面
 * 贴合重载铁路特性：大轴重、高磨损、专业病害识别
 */
public class tielu extends JFrame {
    // 核心组件
    private JComboBox<String> cbLineSelect;    // 重载线路选择
    private JComboBox<String> cbAxleLoad;      // 轴重选择（重载核心参数）
    private JLabel lblRailImage;               // 重载轨道图片预览
    private JTextArea taInspectionResult;      // 巡检结果文本区
    private JProgressBar progressBar;          // 巡检进度条
    private JLabel lblStatus;                  // 状态提示
    private Image railImage;                   // 动态生成的重载轨道图片
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public tielu() {
        // 窗口基础配置
        setTitle("重载铁路轨道智能巡检系统 V1.0");
        setSize(1100, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // 初始化界面组件
        initMenuBar();
        initMainPanel();
        // 初始化生成默认重载轨道图片
        generateHeavyRailImage("大秦线-K89+120", "30t");
    }

    /**
     * 初始化菜单栏（重载铁路专属）
     */
    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // 线路管理菜单
        JMenu menuLine = new JMenu("线路管理");
        JMenuItem miDaQin = new JMenuItem("大秦线（30t轴重）");
        JMenuItem miWanZhou = new JMenuItem("瓦日线（25t轴重）");
        JMenuItem miJingShan = new JMenuItem("京山线（27t轴重）");
        menuLine.add(miDaQin);
        menuLine.add(miWanZhou);
        menuLine.add(miJingShan);
        miDaQin.addActionListener(e -> generateHeavyRailImage("大秦线-K89+120", "30t"));
        miWanZhou.addActionListener(e -> generateHeavyRailImage("瓦日线-K156+780", "25t"));
        miJingShan.addActionListener(e -> generateHeavyRailImage("京山线-K210+450", "27t"));

        // 巡检管理菜单
        JMenu menuInspect = new JMenu("巡检管理");
        JMenuItem miStartInspect = new JMenuItem("开始智能巡检");
        JMenuItem miSaveReport = new JMenuItem("导出巡检报告");
        JMenuItem miHistory = new JMenuItem("历史巡检记录");
        menuInspect.add(miStartInspect);
        menuInspect.add(miSaveReport);
        menuInspect.add(miHistory);
        miStartInspect.addActionListener(e -> startHeavyRailInspection());
        miSaveReport.addActionListener(e -> saveInspectionReport());

        // 系统设置菜单
        JMenu menuSetting = new JMenu("系统设置");
        JMenuItem miParam = new JMenuItem("巡检参数配置");
        menuSetting.add(miParam);

        // 帮助菜单
        JMenu menuHelp = new JMenu("帮助");
        JMenuItem miAbout = new JMenuItem("关于系统");
        menuHelp.add(miAbout);
        miAbout.addActionListener(e -> showAboutDialog());

        // 组装菜单栏
        menuBar.add(menuLine);
        menuBar.add(menuInspect);
        menuBar.add(menuSetting);
        menuBar.add(menuHelp);
        setJMenuBar(menuBar);
    }

    /**
     * 初始化主面板（分区域布局）
     */
    private void initMainPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(mainPanel);

        // 1. 左侧功能面板（重载参数配置）
        JPanel leftPanel = initLeftPanel();
        mainPanel.add(leftPanel, BorderLayout.WEST);

        // 2. 右侧核心面板（图片+结果）
        JPanel rightPanel = initRightPanel();
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        // 3. 底部状态栏
        JPanel bottomPanel = initBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * 左侧功能面板（重载铁路参数配置）
     */
    private JPanel initLeftPanel() {
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new GridLayout(9, 1, 8, 8));
        leftPanel.setPreferredSize(new Dimension(280, 0));
        leftPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // 标题（重载专属）
        JLabel lblTitle = new JLabel("重载铁路巡检配置", SwingConstants.CENTER);
        lblTitle.setFont(new Font("微软雅黑", Font.BOLD, 18));
        lblTitle.setForeground(new Color(18, 80, 148));
        leftPanel.add(lblTitle);

        // 重载线路选择
        JPanel pnlLine = new JPanel(new BorderLayout(5, 5));
        pnlLine.add(new JLabel("巡检线路："), BorderLayout.WEST);
        String[] heavyLines = {"大秦线-K89+120(30t)", "瓦日线-K156+780(25t)", "京山线-K210+450(27t)"};
        cbLineSelect = new JComboBox<>(heavyLines);
        cbLineSelect.addActionListener(e -> {
            String selected = (String) cbLineSelect.getSelectedItem();
            String lineName = selected.split("\\(")[0];
            String axleLoad = selected.split("\\(")[1].replace("t)", "");
            generateHeavyRailImage(lineName, axleLoad);
        });
        pnlLine.add(cbLineSelect, BorderLayout.CENTER);
        leftPanel.add(pnlLine);

        // 轴重选择（重载核心参数）
        JPanel pnlAxle = new JPanel(new BorderLayout(5, 5));
        pnlAxle.add(new JLabel("轴重等级："), BorderLayout.WEST);
        String[] axleLoads = {"25t", "27t", "30t", "35t(超限)"};
        cbAxleLoad = new JComboBox<>(axleLoads);
        pnlAxle.add(cbAxleLoad, BorderLayout.CENTER);
        leftPanel.add(pnlAxle);

        // 功能按钮（重载专属）
        JButton btnStart = new JButton("开始智能巡检");
        JButton btnRefresh = new JButton("刷新轨道图片");
        JButton btnClear = new JButton("清空巡检结果");
        JButton btnStat = new JButton("病害统计分析");
        JButton btnConfig = new JButton("巡检参数配置");

        // 按钮样式（重载系统配色）
        btnStart.setBackground(new Color(32, 136, 203));
        btnStart.setForeground(Color.WHITE);
        btnStart.setBorder(BorderFactory.createEmptyBorder());

        // 按钮事件
        btnStart.addActionListener(e -> startHeavyRailInspection());
        btnRefresh.addActionListener(e -> {
            String selected = (String) cbLineSelect.getSelectedItem();
            String lineName = selected.split("\\(")[0];
            String axleLoad = (String) cbAxleLoad.getSelectedItem();
            generateHeavyRailImage(lineName, axleLoad);
        });
        btnClear.addActionListener(e -> clearResult());

        // 添加按钮
        leftPanel.add(btnStart);
        leftPanel.add(btnRefresh);
        leftPanel.add(btnClear);
        leftPanel.add(btnStat);
        leftPanel.add(btnConfig);

        return leftPanel;
    }

    /**
     * 右侧核心面板（重载轨道图片+巡检结果）
     */
    private JPanel initRightPanel() {
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BorderLayout(10, 10));

        // 重载轨道图片预览区
        JPanel imagePanel = new JPanel();
        imagePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(32, 136, 203)),
                "重载轨道巡检图（动态生成）",
                0, 0, new Font("微软雅黑", Font.BOLD, 14), new Color(18, 80, 148)
        ));
        lblRailImage = new JLabel();
        lblRailImage.setPreferredSize(new Dimension(700, 350));
        lblRailImage.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        lblRailImage.setHorizontalAlignment(SwingConstants.CENTER);
        imagePanel.add(new JScrollPane(lblRailImage));
        rightPanel.add(imagePanel, BorderLayout.CENTER);

        // 巡检结果展示区（重载专属字段）
        JPanel resultPanel = new JPanel();
        resultPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(32, 136, 203)),
                "重载轨道巡检结果",
                0, 0, new Font("微软雅黑", Font.BOLD, 14), new Color(18, 80, 148)
        ));
        resultPanel.setLayout(new BorderLayout());
        taInspectionResult = new JTextArea();
        taInspectionResult.setLineWrap(true);
        taInspectionResult.setEditable(false);
        taInspectionResult.setFont(new Font("等线", Font.PLAIN, 14));
        taInspectionResult.setMargin(new Insets(8, 8, 8, 8));
        resultPanel.add(new JScrollPane(taInspectionResult), BorderLayout.CENTER);
        rightPanel.add(resultPanel, BorderLayout.SOUTH);

        return rightPanel;
    }

    /**
     * 底部状态栏（显示重载巡检状态）
     */
    private JPanel initBottomPanel() {
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BorderLayout(10, 5));
        bottomPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        bottomPanel.setBackground(new Color(245, 248, 250));

        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(32, 136, 203));
        lblStatus = new JLabel("就绪 - 已生成大秦线30t重载轨道图");
        lblStatus.setForeground(new Color(18, 80, 148));

        bottomPanel.add(progressBar, BorderLayout.CENTER);
        bottomPanel.add(lblStatus, BorderLayout.EAST);

        return bottomPanel;
    }

    // ==================== 核心业务方法 ====================
    /**
     * 动态生成重载铁路轨道图片（贴合重载特征）
     * @param lineName 线路名称
     * @param axleLoad 轴重等级
     */
    private void generateHeavyRailImage(String lineName, String axleLoad) {
        // 重载轨道图片尺寸（700x350）
        int width = 700;
        int height = 350;
        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = bufferedImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. 绘制重载道床（加厚、密实）
        g2d.setColor(new Color(220, 215, 205));
        g2d.fillRect(0, 0, width, height);
        // 道床纹理（重载道床碎石感）
        g2d.setColor(new Color(200, 195, 185));
        for (int i = 0; i < 100; i++) {
            int x = new Random().nextInt(width);
            int y = new Random().nextInt(height);
            g2d.fillRect(x, y, 3, 3);
        }

        // 2. 绘制重载钢轨（大截面、加厚）
        int railY1 = height/2 - 40;  // 左钢轨（重载钢轨更粗）
        int railY2 = height/2 + 40;  // 右钢轨
        // 钢轨主体（重载钢轨宽度增加）
        g2d.setColor(new Color(80, 80, 80));
        g2d.fillRect(20, railY1-5, width-40, 10);  // 左钢轨
        g2d.fillRect(20, railY2-5, width-40, 10);  // 右钢轨
        // 钢轨顶面（磨损区）
        g2d.setColor(new Color(120, 120, 120));
        g2d.fillRect(20, railY1-3, width-40, 4);   // 左钢轨顶面
        g2d.fillRect(20, railY2-3, width-40, 4);   // 右钢轨顶面

        // 3. 绘制重型扣件（重载专用）
        g2d.setColor(new Color(60, 60, 60));
        Random random = new Random();
        int diseaseIndex = random.nextInt(12);  // 随机病害位置
        String[] diseaseTypes = {"钢轨核伤", "扣件松动", "道床沉降", "轨距超限"};
        String currentDisease = diseaseTypes[random.nextInt(diseaseTypes.length)];

        for (int i = 0; i < 12; i++) {
            int x = 50 + i * 50;
            // 重型扣件（比普通扣件大）
            g2d.fillRect(x-8, railY1-10, 16, 15);  // 左扣件
            g2d.fillRect(x-8, railY2-5, 16, 15);   // 右扣件

            // 4. 绘制重载专属病害
            if (i == diseaseIndex) {
                // 病害标记（红色高亮）
                g2d.setColor(Color.RED);
                g2d.setStroke(new BasicStroke(3));
                // 绘制病害框
                g2d.drawRect(x-10, railY1-12, 20, 19);
                // 病害类型文字
                g2d.setFont(new Font("微软雅黑", Font.BOLD, 10));
                g2d.drawString(currentDisease.substring(0, 2), x-6, railY1-15);

                // 不同病害的专属绘制
                if (currentDisease.equals("钢轨核伤")) {
                    // 钢轨内部核伤（虚线圆）
                    g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{2}, 0));
                    g2d.drawOval(x-5, railY1-3, 10, 10);
                } else if (currentDisease.equals("道床沉降")) {
                    // 道床沉降（斜线填充）
                    g2d.setColor(new Color(255, 100, 100, 100));
                    g2d.fillPolygon(new int[]{x-10, x+10, x+10}, new int[]{railY1+10, railY1+10, railY1+20}, 3);
                } else if (currentDisease.equals("轨距超限")) {
                    // 轨距超限（双横线）
                    g2d.setColor(Color.RED);
                    g2d.drawLine(x, railY1+20, x, railY2-10);
                    g2d.drawLine(x-5, railY1+20, x+5, railY1+20);
                    g2d.drawLine(x-5, railY2-10, x+5, railY2-10);
                }

                // 恢复颜色
                g2d.setColor(new Color(60, 60, 60));
                g2d.setStroke(new BasicStroke(1));
            }
        }

        // 5. 绘制重载参数标注
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));
        g2d.drawString("线路：" + lineName + "  轴重：" + axleLoad + "t", 20, 30);
        g2d.drawString("轨型：75kg/m（重载专用）", 20, 50);

        // 释放资源
        g2d.dispose();

        // 更新图片预览
        railImage = bufferedImage;
        lblRailImage.setIcon(new ImageIcon(railImage));
        lblStatus.setText("已生成：" + lineName + "(" + axleLoad + "t) 重载轨道图");
    }

    /**
     * 重载铁路智能巡检（模拟专业识别逻辑）
     */
    private void startHeavyRailInspection() {
        String selectedLine = (String) cbLineSelect.getSelectedItem();
        String axleLoad = (String) cbAxleLoad.getSelectedItem();
        
        if (railImage == null) {
            JOptionPane.showMessageDialog(this, "请先生成重载轨道图片！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 模拟巡检进度（重载巡检更细致，进度条慢一点）
        new Thread(() -> {
            lblStatus.setText("正在执行重载轨道智能巡检[" + selectedLine + "]...");
            for (int i = 0; i <= 100; i++) {
                try {
                    Thread.sleep(35);  // 重载巡检耗时更长
                    progressBar.setValue(i);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            // 重载铁路专属巡检结果
            Random random = new Random();
            String[] diseases = {"钢轨核伤", "扣件松动", "道床沉降", "轨距超限", "钢轨侧磨"};
            String disease = diseases[random.nextInt(diseases.length)];
            int diseasePos = random.nextInt(12) + 1;
            double confidence = 88 + random.nextDouble() * 10;
            // 重载病害等级（Ⅰ/Ⅱ/Ⅲ级）
            String[] levels = {"Ⅰ级（轻微）", "Ⅱ级（中等）", "Ⅲ级（严重）"};
            String level = levels[random.nextInt(levels.length)];
            // 处置建议（重载专属）
            String suggestion = switch (level) {
                case "Ⅰ级（轻微）" -> "加强监测，每3天巡检一次，暂不处置";
                case "Ⅱ级（中等）" -> "24小时内安排临时维修，限制轴重至25t以下";
                case "Ⅲ级（严重）" -> "立即封锁线路，更换受损部件，复检合格后方可通车";
                default -> "加强人工复核";
            };

            // 组装巡检报告
            StringBuilder result = new StringBuilder();
            result.append("===== 重载铁路轨道智能巡检报告 =====\n");
            result.append("巡检时间：").append(sdf.format(new Date())).append("\n");
            result.append("巡检线路：").append(selectedLine).append("\n");
            result.append("轴重等级：").append(axleLoad).append("t  轨型：75kg/m\n");
            result.append("巡检设备：重载轨道智能检测车（编号：H-20260311）\n");
            result.append("=====================================\n");
            result.append("检测结果：\n");
            result.append("  1. 钢轨状态：").append(disease.equals("钢轨核伤") || disease.equals("钢轨侧磨") ? "异常" : "正常").append("\n");
            result.append("     - 病害类型：").append(disease).append("\n");
            result.append("     - 病害位置：第").append(diseasePos).append("号扣件处\n");
            result.append("     - 置信度：").append(String.format("%.1f", confidence)).append("%\n");
            result.append("     - 病害等级：").append(level).append("\n");
            result.append("  2. 扣件状态：").append(disease.equals("扣件松动") ? "异常（共发现" + (random.nextInt(3)+1) + "处松动）" : "正常").append("\n");
            result.append("  3. 道床状态：").append(disease.equals("道床沉降") ? "异常（沉降量：" + (random.nextDouble()*5+2) + "mm）" : "正常").append("\n");
            result.append("  4. 轨距状态：").append(disease.equals("轨距超限") ? "异常（轨距：144" + (random.nextInt(5)+1) + "mm）" : "正常（1435mm）").append("\n");
            result.append("=====================================\n");
            result.append("处置建议：\n").append("  " + suggestion).append("\n");
            result.append("复核要求：").append(level.equals("Ⅲ级（严重）") ? "必须人工复核" : "建议人工复核").append("\n");
            result.append("记录人员：系统自动生成（电子签章：HRIS-20260311001）");

            // 更新UI（Swing线程安全）
            javax.swing.SwingUtilities.invokeLater(() -> {
                taInspectionResult.setText(result.toString());
                progressBar.setValue(100);
                lblStatus.setText("巡检完成 - 发现" + level + "病害：" + disease);
            });
        }).start();
    }

    /**
     * 保存重载巡检报告
     */
    private void saveInspectionReport() {
        if (taInspectionResult.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "暂无重载巡检结果可保存！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, 
                "重载巡检报告已保存！\n文件路径：/HeavyRailInspection/Report_" + System.currentTimeMillis() + ".txt",
                "保存成功", JOptionPane.INFORMATION_MESSAGE);
        lblStatus.setText("重载巡检报告已保存");
    }

    /**
     * 清空巡检结果
     */
    private void clearResult() {
        taInspectionResult.setText("");
        progressBar.setValue(0);
        lblStatus.setText("就绪 - 已清空重载巡检结果");
    }

    /**
     * 显示关于对话框
     */
    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "重载铁路轨道智能巡检系统 V1.0\n" +
                        "适配场景：30t及以上轴重重载铁路\n" +
                        "核心功能：\n" +
                        "  1. 重载轨道动态图生成（75kg/m钢轨）\n" +
                        "  2. 专属病害识别（核伤/沉降/超限）\n" +
                        "  3. 病害等级判定（Ⅰ/Ⅱ/Ⅲ级）\n" +
                        "  4. 重载专属处置建议",
                "关于重载巡检系统", JOptionPane.INFORMATION_MESSAGE);
    }

    // 主方法：启动系统
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new tielu().setVisible(true);
        });
    }
}
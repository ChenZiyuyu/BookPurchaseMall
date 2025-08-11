import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
//可以被原子性更新的对象引用容器

class Book {
    private final String title;
    private final String author;
    private final double price;
    private final String imagePath;

    public Book(String title, String author, double price, String imagePath) {
        this.title = title;
        this.author = author;
        this.price = price;
        this.imagePath = imagePath;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public double getPrice() { return price; }
    public String getImagePath() { return imagePath; }

    @Override
    public String toString() {
        return String.format("《%s》 - %s - ¥%.2f", title, author, price);
    }
}
/**
 * 用户类 (无变化)
 */
class User {
    private final String username;
    private final String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}



class RoundedButton extends JButton {
    private Color backgroundColor;
    private Color hoverColor;

    public RoundedButton(String text, Color background, Color hover) {
        super(text);
        this.backgroundColor = background;
        this.hoverColor = hover;

        setBackground(backgroundColor);
        setForeground(Color.WHITE);
        setFont(new Font("微软雅黑", Font.BOLD, 14));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 20, 10, 20));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(hoverColor);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(backgroundColor);
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        // 使用圆角矩形绘制按钮背景
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
        g2.dispose();

        super.paintComponent(g); 
    }
}


/**
 * 主程序：购书商城
 */
public class Bookstore extends JFrame {

    // --- 全局样式定义 ---
    private static final class ColorTheme {
        static final Color BACKGROUND = new Color(248, 249, 250);
        static final Color PRIMARY = new Color(10, 55, 128);
        static final Color PRIMARY_HOVER = new Color(20, 75, 148);
        static final Color TEXT_PRIMARY = new Color(33, 37, 41);
        static final Color TEXT_SECONDARY = new Color(108, 117, 125);
        static final Color TEXT_UNSELECTED_TAB = new Color(80, 80, 80);
        static final Color BORDER = new Color(222, 226, 230);
        static final Color ACCENT_RED = new Color(220, 53, 69);
    }

    private static final Font FONT_BODY = new Font("微软雅黑", Font.PLAIN, 14);
    private static final Font FONT_TITLE = new Font("微软雅黑", Font.BOLD, 16);
    private static final Font FONT_SECTION_TITLE = new Font("微软雅黑", Font.BOLD, 22);

    // --- 数据存储 ---
    private static final List<User> users = new ArrayList<>();
    private static final List<Book> recommendedBooks = new ArrayList<>();
    private static final List<Book> newArrivals = new ArrayList<>();
    private static final List<Book> shoppingCart = new ArrayList<>();
    private static final List<Book> purchaseHistory = new ArrayList<>();

    private JPanel cartPanel;
    private JPanel historyPanel;
    private JLabel totalLabel;

    static {
        users.add(new User("czy", "111"));
//        users.add(new User("guest", "guest"));
        recommendedBooks.add(new Book("三体", "刘慈欣", 93.00,"resource/image/santi.jpg"));
        recommendedBooks.add(new Book("活着", "余华", 23.90,"resource/image/huozhe.jpg"));
        recommendedBooks.add(new Book("百年孤独", "[哥] 加西亚·马尔克斯", 69.90,"resource/image/bainian.jpg"));
        recommendedBooks.add(new Book("白夜行", "[日] 东野圭吾", 59.90,"resource/image/baiye.jpg"));
        recommendedBooks.add(new Book("1984", "[英] 乔治·奥威尔", 45.00,"resource/image/19.jpg"));
        recommendedBooks.add(new Book("人类简史", "[以] 尤瓦尔·赫拉利", 68.00,"resource/image/renlei.jpg"));
        recommendedBooks.add(new Book("挪威的森林", "[日] 村上春树", 49.50,"resource/image/nuowei.jpg"));
        recommendedBooks.add(new Book("追风筝的人", "[美] 卡勒德·胡赛尼", 39.00,"resource/image/zhui.jpg"));
        newArrivals.add(new Book("长安的荔枝", "马伯庸", 52.00,"resource/image/changan.jpg"));
        newArrivals.add(new Book("你当像鸟飞往你的山", "[美] 塔拉·韦斯特弗", 59.00,"resource/image/dangni.jpg"));
        newArrivals.add(new Book("克拉拉与太阳", "[英] 石黑一雄", 68.00,"resource/image/kela.jpg"));
        newArrivals.add(new Book("翦商", "李硕", 108.00,"resource/image/shang.jpg"));
        newArrivals.add(new Book("也许你该找个人聊聊", "[美] 洛莉·戈特利布", 69.80,"resource/image/yexu.jpg"));
        newArrivals.add(new Book("明朝那些事儿", "当年明月", 478.80,"resource/image/mingchao.jpg"));
        newArrivals.add(new Book("认知觉醒", "周岭", 49.80,"resource/image/renzhi.jpg"));
        newArrivals.add(new Book("法治的细节", "罗翔", 59.00,"resource/image/fazhi.jpg"));
    }

    public Bookstore() {
        setTitle("在线购书商城");
        setMinimumSize(new Dimension(800, 600));
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // --- 全局UI样式设置 ---
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));
        UIManager.put("TabbedPane.focus", new Color(0,0,0,0));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(FONT_BODY);
        // 使用HTML来格式化Tab标题，以便应用图标
        tabbedPane.addTab("<html><body>📚 图书商城</body></html>", createBookstoreTab());
        tabbedPane.addTab("<html><body>🛒 购物车</body></html>", createShoppingCartTab());
        tabbedPane.addTab("<html><body>📜 购买记录</body></html>", createPurchaseHistoryTab());

        // 设置初始和后续Tab的颜色
        updateTabColors(tabbedPane);
        tabbedPane.addChangeListener(e -> updateTabColors(tabbedPane));

        add(tabbedPane);
    }

    // --- 核心功能方法 ---
//卡片颜色 监听事件
    private void updateTabColors(JTabbedPane tabbedPane) {
        int selectedIndex = tabbedPane.getSelectedIndex();
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            if (i == selectedIndex) {
                tabbedPane.setBackgroundAt(i, ColorTheme.PRIMARY);
                tabbedPane.setForegroundAt(i, Color.WHITE);
            } else {
                tabbedPane.setBackgroundAt(i, ColorTheme.BACKGROUND);
                tabbedPane.setForegroundAt(i, ColorTheme.TEXT_UNSELECTED_TAB);
            }
        }
    }

    private void performCheckout() {
        if (shoppingCart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "购物车是空的！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        double total = shoppingCart.stream().mapToDouble(Book::getPrice).sum();
        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("您确定要购买这 %d 件商品吗？\n总金额: ¥%.2f", shoppingCart.size(), total),
                "确认购买", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            purchaseHistory.addAll(shoppingCart);
            shoppingCart.clear();
            JOptionPane.showMessageDialog(this, "购买成功！感谢您的惠顾！", "成功", JOptionPane.INFORMATION_MESSAGE);
            updateShoppingCartPanel();
            updatePurchaseHistoryPanel();
        }
    }

    // --- UI组件创建与更新 ---

    private JComponent createBookstoreTab() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(ColorTheme.BACKGROUND);

        mainPanel.add(createSectionTitle("精品推荐"));
        mainPanel.add(createBookGridPanel(recommendedBooks));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(createSectionTitle("好书上新"));
        mainPanel.add(createBookGridPanel(newArrivals));

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private JComponent createShoppingCartTab() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(ColorTheme.BACKGROUND);

        // 使用JScrollPane包裹cartPanel，并设置边框
        cartPanel = new JPanel();
        JScrollPane scrollPane = new JScrollPane(cartPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(ColorTheme.BORDER));
        scrollPane.getViewport().setBackground(ColorTheme.BACKGROUND);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel checkoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        checkoutPanel.setBackground(ColorTheme.BACKGROUND);
        totalLabel = new JLabel();
        totalLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        JButton checkoutButton = new RoundedButton("立即结算", ColorTheme.PRIMARY, ColorTheme.PRIMARY_HOVER);
        checkoutButton.addActionListener(e -> performCheckout());

        checkoutPanel.add(totalLabel);
        checkoutPanel.add(checkoutButton);
        mainPanel.add(checkoutPanel, BorderLayout.SOUTH);

        updateShoppingCartPanel();
        return mainPanel;
    }
//购买
    private JComponent createPurchaseHistoryTab() {
        historyPanel = new JPanel();
        historyPanel.setBackground(ColorTheme.BACKGROUND);

        // JScrollPane应该包裹historyPanel
        JScrollPane scrollPane = new JScrollPane(historyPanel);
        scrollPane.setBorder(new EmptyBorder(10,10,10,10));
        scrollPane.getViewport().setBackground(ColorTheme.BACKGROUND);
        scrollPane.setBorder(BorderFactory.createLineBorder(ColorTheme.BORDER));

        updatePurchaseHistoryPanel();
        return scrollPane;
    }

    private void updateShoppingCartPanel() {
        cartPanel.removeAll();
        cartPanel.setBackground(ColorTheme.BACKGROUND);
        double total = 0.0;

        if (shoppingCart.isEmpty()) {
            cartPanel.setLayout(new GridBagLayout());
            JLabel emptyLabel = new JLabel("购物车是空的，快去逛逛吧！");
            emptyLabel.setFont(FONT_SECTION_TITLE);
            emptyLabel.setForeground(ColorTheme.TEXT_SECONDARY);
            cartPanel.add(emptyLabel);
        } else {
            cartPanel.setLayout(new BoxLayout(cartPanel, BoxLayout.Y_AXIS));
            cartPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
            //加法功能
            for (Book book : new ArrayList<>(shoppingCart)) {
                cartPanel.add(createCartItemPanel(book));
                cartPanel.add(Box.createRigidArea(new Dimension(0, 5)));
                total += book.getPrice();
            }
        }

        totalLabel.setText(String.format("总金额: ¥%.2f", total));
        cartPanel.revalidate();
        cartPanel.repaint();
    }

    private void updatePurchaseHistoryPanel() {
        historyPanel.removeAll();
        if (purchaseHistory.isEmpty()) {
            historyPanel.setLayout(new GridBagLayout());
            JLabel emptyLabel = new JLabel("您还没有购买过任何商品。");
            emptyLabel.setFont(FONT_SECTION_TITLE);
            emptyLabel.setForeground(ColorTheme.TEXT_SECONDARY);
            historyPanel.add(emptyLabel);
        } else {
            historyPanel.setLayout(new BoxLayout(historyPanel, BoxLayout.Y_AXIS));
            historyPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
            for (Book book : purchaseHistory) {
                historyPanel.add(createHistoryItemPanel(book));
                historyPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            }
        }
        historyPanel.revalidate();
        historyPanel.repaint();
    }

    // --- UI组件创建辅助方法 ---

    private JPanel createCartItemPanel(Book book) {
        JPanel itemPanel = new JPanel(new BorderLayout(15, 0));
        itemPanel.setBackground(Color.WHITE);
        itemPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorTheme.BORDER),
                new EmptyBorder(10, 15, 10, 15)
        ));

        // --- 尺寸适配的关键 ---
        int fixedHeight = 60;
        itemPanel.setPreferredSize(new Dimension(1, fixedHeight));
        itemPanel.setMaximumSize(new Dimension(Short.MAX_VALUE, fixedHeight));
        itemPanel.setMinimumSize(new Dimension(200, fixedHeight));


        JLabel bookLabel = new JLabel(book.toString());
        bookLabel.setFont(FONT_BODY);

        JButton removeButton = new RoundedButton("移除", ColorTheme.ACCENT_RED, ColorTheme.ACCENT_RED.darker());
        removeButton.addActionListener(e -> {
            shoppingCart.remove(book);
            updateShoppingCartPanel();
        });

        itemPanel.add(bookLabel, BorderLayout.CENTER);
        itemPanel.add(removeButton, BorderLayout.EAST);
        return itemPanel;
    }


    private JPanel createHistoryItemPanel(Book book) {
        JPanel itemPanel = new JPanel(new BorderLayout());
        itemPanel.setBackground(Color.WHITE);
        itemPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorTheme.BORDER),
                new EmptyBorder(10, 15, 10, 15)
        ));


        int fixedHeight = 50;
        itemPanel.setPreferredSize(new Dimension(1, fixedHeight));
        itemPanel.setMaximumSize(new Dimension(Short.MAX_VALUE, fixedHeight));
        itemPanel.setMinimumSize(new Dimension(200, fixedHeight));

        JLabel bookLabel = new JLabel(book.toString());
        bookLabel.setFont(FONT_BODY);
        itemPanel.add(bookLabel, BorderLayout.CENTER);

        return itemPanel;
    }

    private JPanel createSectionTitle(String title) {
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(ColorTheme.BACKGROUND);
        titlePanel.setBorder(new EmptyBorder(20, 0, 10, 0));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SECTION_TITLE);
        titleLabel.setForeground(ColorTheme.TEXT_PRIMARY);
        titlePanel.add(titleLabel);
        return titlePanel;
    }

    private JPanel createBookGridPanel(List<Book> books) {
        JPanel gridPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        gridPanel.setBackground(ColorTheme.BACKGROUND);
        gridPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        for (Book book : books) {
            gridPanel.add(createSingleBookPanel(book));
        }
        return gridPanel;
    }    private JPanel createSingleBookPanel(Book book) {
        JPanel bookPanel = new JPanel(new BorderLayout(10, 10));
        bookPanel.setBackground(Color.WHITE);
        bookPanel.setBorder(BorderFactory.createLineBorder(ColorTheme.BORDER));

        // 创建图片标签
        JLabel coverLabel = new JLabel();
        coverLabel.setHorizontalAlignment(SwingConstants.CENTER);
        coverLabel.setOpaque(true);
        coverLabel.setBackground(Color.WHITE);

        // 尝试加载图片
        try {
            ImageIcon originalIcon = new ImageIcon(book.getImagePath());
            if (originalIcon.getIconWidth() > 0) {
                // 缩放图片到合适大小
                Image scaledImage = originalIcon.getImage().getScaledInstance(120, 160, Image.SCALE_SMOOTH);
                coverLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                // 如果图片加载失败，显示默认图标
                coverLabel.setText("📖");
                coverLabel.setFont(new Font("Arial", Font.PLAIN, 80));
                coverLabel.setForeground(ColorTheme.BORDER);
            }
        } catch (Exception e) {
            // 如果出现异常，显示默认图标
            coverLabel.setText("📖");
            coverLabel.setFont(new Font("Arial", Font.PLAIN, 80));
            coverLabel.setForeground(ColorTheme.BORDER);
        }

        bookPanel.add(coverLabel, BorderLayout.CENTER);

        JPanel infoTextPanel = new JPanel();
        infoTextPanel.setLayout(new BoxLayout(infoTextPanel, BoxLayout.Y_AXIS));
        infoTextPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(book.getTitle());
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(ColorTheme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // 设置居中对齐

        JLabel authorLabel = new JLabel(book.getAuthor());
        authorLabel.setFont(FONT_BODY);
        authorLabel.setForeground(ColorTheme.TEXT_SECONDARY);
        authorLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // 设置居中对齐

        JLabel priceLabel = new JLabel(String.format("¥%.2f", book.getPrice()));
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        priceLabel.setForeground(ColorTheme.ACCENT_RED);
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // 设置居中对齐

        infoTextPanel.add(Box.createVerticalStrut(5));
        infoTextPanel.add(titleLabel);

        infoTextPanel.add(Box.createVerticalStrut(5));
        infoTextPanel.add(authorLabel);
        infoTextPanel.add(Box.createVerticalStrut(5));
        infoTextPanel.add(priceLabel);
        infoTextPanel.add(Box.createVerticalStrut(10));

        // --- 按钮和底部面板 ---
        JButton addButton = new RoundedButton("加入购物车", ColorTheme.PRIMARY, ColorTheme.PRIMARY_HOVER);
        addButton.addActionListener(e -> {
            shoppingCart.add(book);
            JLabel message = new JLabel("《" + book.getTitle() + "》已加入购物车！");
            message.setFont(FONT_BODY);
            JOptionPane.showMessageDialog(this, message, "添加成功", JOptionPane.PLAIN_MESSAGE);
            updateShoppingCartPanel();
        });

        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        southPanel.setBackground(Color.WHITE);
        infoTextPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        southPanel.add(infoTextPanel);
        southPanel.add(addButton);
        southPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        bookPanel.add(southPanel, BorderLayout.SOUTH);
        return bookPanel;
    }

    // --- 登录逻辑 ---
    private static boolean checkLogin(String username, char[] password) {
        return users.stream().anyMatch(user -> user.getUsername().equals(username) && user.getPassword().equals(new String(password)));
    }

    private static void showLoginDialog() {
        JDialog loginDialog = new JDialog((Frame) null, "欢迎登录", true);
        loginDialog.setSize(380, 240);
        loginDialog.setLocationRelativeTo(null);
        loginDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        loginDialog.getContentPane().setBackground(ColorTheme.BACKGROUND);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ColorTheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLabel = new JLabel("用户名:");
        userLabel.setFont(FONT_BODY);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(userLabel, gbc);

        JTextField userText = new JTextField(20);
        userText.setFont(FONT_BODY);
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(userText, gbc);

        JLabel passLabel = new JLabel("密  码:");
        passLabel.setFont(FONT_BODY);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(passLabel, gbc);

        JPasswordField passText = new JPasswordField(20);
        passText.setFont(FONT_BODY);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(passText, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setBackground(ColorTheme.BACKGROUND);
        JButton loginButton = new RoundedButton("登 录", ColorTheme.PRIMARY, ColorTheme.PRIMARY_HOVER);
        buttonPanel.add(loginButton);
        gbc.gridx = 1; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        panel.add(buttonPanel, gbc);

        AtomicReference<Boolean> loginSuccess = new AtomicReference<>(false);
        loginButton.addActionListener(e -> {
            if (checkLogin(userText.getText(), passText.getPassword())) {
                loginSuccess.set(true);
                loginDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(loginDialog, "用户名或密码错误!", "登录失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        loginDialog.add(panel);
        loginDialog.getRootPane().setDefaultButton(loginButton);
        loginDialog.setVisible(true);

        if (loginSuccess.get()) {
            new Bookstore().setVisible(true);
        } else {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Bookstore::showLoginDialog);
    }

}
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LibraryManagement extends JFrame {
    private JTabbedPane tabbedPane;
    private JPanel addPanel, viewPanel, editPanel, deletePanel;
    private JTextField idField, titleField, authorField, publisherField, yearField, isbnField, copiesField;
    private JTable booksTable;
    private DefaultTableModel tableModel;
    private Connection connection;

    public LibraryManagement() {
        setTitle("Enhanced Library Management System");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        initDatabase();
        initComponents();
        setVisible(true);
    }

    private void initDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/library", "root", "nayan@041");
            Statement stmt = connection.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS book (id VARCHAR(20) PRIMARY KEY, title VARCHAR(100), author VARCHAR(100), publisher VARCHAR(100), year VARCHAR(4), isbn VARCHAR(20), copies VARCHAR(5))");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error connecting to database: " + e.getMessage());
        }
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        addPanel = createPanel("D:\\library\\scr\\resources\\img1.png");
        viewPanel = createPanel("D:\\library\\scr\\resources\\img2.png");
        editPanel = createPanel("D:\\library\\scr\\resources\\img3.png");
        deletePanel = createPanel("D:\\library\\scr\\resources\\img4.png");

        tabbedPane.addTab("Add Book", addPanel);
        tabbedPane.addTab("View Books", viewPanel);
        tabbedPane.addTab("Edit Book", editPanel);
        tabbedPane.addTab("Delete Book", deletePanel);

        add(tabbedPane);

        initAddPanel();
        initViewPanel();
        initEditPanel();
        initDeletePanel();
    }

    private JPanel createPanel(String backgroundImagePath) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                try {
                    Image img = new ImageIcon(backgroundImagePath).getImage();
                    g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private void initAddPanel() {
        JPanel inputPanel = new JPanel(new GridLayout(7, 2, 5, 5));
        inputPanel.setOpaque(false);

        idField = new JTextField(10);
        titleField = new JTextField(20);
        authorField = new JTextField(20);
        publisherField = new JTextField(20);
        yearField = new JTextField(10);
        isbnField = new JTextField(20);
        copiesField = new JTextField(10);

        inputPanel.add(createLabel("Book ID:"));
        inputPanel.add(idField);
        inputPanel.add(createLabel("Title:"));
        inputPanel.add(titleField);
        inputPanel.add(createLabel("Author:"));
        inputPanel.add(authorField);
        inputPanel.add(createLabel("Publisher:"));
        inputPanel.add(publisherField);
        inputPanel.add(createLabel("Year:"));
        inputPanel.add(yearField);
        inputPanel.add(createLabel("ISBN:"));
        inputPanel.add(isbnField);
        inputPanel.add(createLabel("Copies:"));
        inputPanel.add(copiesField);

        JButton addButton = new JButton("Add Book");
        addButton.addActionListener(e -> addBook());

        addPanel.add(Box.createVerticalGlue());
        addPanel.add(inputPanel);
        addPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        addPanel.add(addButton);
        addPanel.add(Box.createVerticalGlue());
    }

    private void initViewPanel() {
        tableModel = new DefaultTableModel(new String[]{"ID", "Title", "Author", "Publisher", "Year", "ISBN", "Copies"}, 0);
        booksTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(booksTable);
        scrollPane.setPreferredSize(new Dimension(700, 400));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshBookList());

        viewPanel.add(Box.createVerticalGlue());
        viewPanel.add(scrollPane);
        viewPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        viewPanel.add(refreshButton);
        viewPanel.add(Box.createVerticalGlue());

        refreshBookList();
    }

    private void initEditPanel() {
        JPanel inputPanel = new JPanel(new GridLayout(8, 2, 5, 5));
        inputPanel.setOpaque(false);

        JTextField editIdField = new JTextField(10);
        JTextField editTitleField = new JTextField(20);
        JTextField editAuthorField = new JTextField(20);
        JTextField editPublisherField = new JTextField(20);
        JTextField editYearField = new JTextField(10);
        JTextField editIsbnField = new JTextField(20);
        JTextField editCopiesField = new JTextField(10);

        inputPanel.add(createLabel("Book ID to Edit:"));
        inputPanel.add(editIdField);
        inputPanel.add(createLabel("New Title:"));
        inputPanel.add(editTitleField);
        inputPanel.add(createLabel("New Author:"));
        inputPanel.add(editAuthorField);
        inputPanel.add(createLabel("New Publisher:"));
        inputPanel.add(editPublisherField);
        inputPanel.add(createLabel("New Year:"));
        inputPanel.add(editYearField);
        inputPanel.add(createLabel("New ISBN:"));
        inputPanel.add(editIsbnField);
        inputPanel.add(createLabel("New Copies:"));
        inputPanel.add(editCopiesField);

        JButton editButton = new JButton("Edit Book");
        editButton.addActionListener(e -> editBook(editIdField.getText(), editTitleField.getText(),
                editAuthorField.getText(), editPublisherField.getText(), editYearField.getText(),
                editIsbnField.getText(), editCopiesField.getText()));

        editPanel.add(Box.createVerticalGlue());
        editPanel.add(inputPanel);
        editPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        editPanel.add(editButton);
        editPanel.add(Box.createVerticalGlue());
    }

    private void initDeletePanel() {
        JPanel inputPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        inputPanel.setOpaque(false);

        JTextField deleteIdField = new JTextField(10);

        inputPanel.add(createLabel("Book ID to Delete:"));
        inputPanel.add(deleteIdField);

        JButton deleteButton = new JButton("Delete Book");
        deleteButton.addActionListener(e -> deleteBook(deleteIdField.getText()));

        deletePanel.add(Box.createVerticalGlue());
        deletePanel.add(inputPanel);
        deletePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        deletePanel.add(deleteButton);
        deletePanel.add(Box.createVerticalGlue());
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    private void addBook() {
        try {
            PreparedStatement pstmt = connection.prepareStatement("INSERT INTO book VALUES (?, ?, ?, ?, ?, ?, ?)");
            pstmt.setString(1, idField.getText());
            pstmt.setString(2, titleField.getText());
            pstmt.setString(3, authorField.getText());
            pstmt.setString(4, publisherField.getText());
            pstmt.setString(5, yearField.getText());
            pstmt.setString(6, isbnField.getText());
            pstmt.setString(7, copiesField.getText());
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Book added successfully");
            clearFields();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding book: " + e.getMessage());
        }
    }

    private void refreshBookList() {
        tableModel.setRowCount(0);
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM book");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getString("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("publisher"),
                        rs.getString("year"),
                        rs.getString("isbn"),
                        rs.getString("copies")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error refreshing book list: " + e.getMessage());
        }
    }

    private void editBook(String id, String title, String author, String publisher, String year, String isbn, String copies) {
        try {
            PreparedStatement pstmt = connection.prepareStatement("UPDATE book SET title=?, author=?, publisher=?, year=?, isbn=?, copies=? WHERE id=?");
            pstmt.setString(1, title);
            pstmt.setString(2, author);
            pstmt.setString(3, publisher);
            pstmt.setString(4, year);
            pstmt.setString(5, isbn);
            pstmt.setString(6, copies);
            pstmt.setString(7, id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                JOptionPane.showMessageDialog(this, "Book updated successfully");
            } else {
                JOptionPane.showMessageDialog(this, "Book not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating book: " + e.getMessage());
        }
    }

    private void deleteBook(String id) {
        try {
            PreparedStatement pstmt = connection.prepareStatement("DELETE FROM book WHERE id=?");
            pstmt.setString(1, id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                JOptionPane.showMessageDialog(this, "Book deleted successfully");
            } else {
                JOptionPane.showMessageDialog(this, "Book not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting book: " + e.getMessage());
        }
    }

    private void clearFields() {
        idField.setText("");
        titleField.setText("");
        authorField.setText("");
        publisherField.setText("");
        yearField.setText("");
        isbnField.setText("");
        copiesField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LibraryManagement::new);
    }
}
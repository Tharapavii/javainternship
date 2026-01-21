package com.mycompany.bankmanagement;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class BankManagement extends JFrame {

    JTable table;
    JTextField txtAccNo, txtName, txtBalance, txtPhone, txtAddress;
    JComboBox<String> cmbType;

    JButton btnAdd, btnUpdate, btnDelete, btnClear, btnRefresh, btnDeposit, btnWithdraw;

    public BankManagement() {
        initUI();
        loadTable();
    }

    // ===== DATABASE CONNECTION =====
    private Connection getCon() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/bankdb?useSSL=false&serverTimezone=UTC",
            "root",
            "Saisree@14"
        );
                
    }

    // ===== UI =====
    private void initUI() {
        setTitle("🏦 Bank Management System");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10,10));

        JLabel title = new JLabel("🏦 Bank Management System", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setOpaque(true);
        title.setBackground(new Color(52,152,219));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        // ===== TABLE =====
        table = new JTable(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID","Account No","Name","Type","Balance","Phone","Address","Created"}
        ));

        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        // ===== FORM =====
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new TitledBorder("Account Details"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6,6,6,6);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel[] labels = {
            new JLabel("Account No"),
            new JLabel("Holder Name"),
            new JLabel("Account Type"),
            new JLabel("Balance"),
            new JLabel("Phone"),
            new JLabel("Address")
        };

        txtAccNo = new JTextField();
        txtName = new JTextField();
        txtBalance = new JTextField();
        txtPhone = new JTextField();
        txtAddress = new JTextField();

        cmbType = new JComboBox<>(new String[]{"Savings","Current","Fixed"});

        Component[] fields = {
            txtAccNo, txtName, cmbType, txtBalance, txtPhone, txtAddress
        };

        for(int i=0;i<labels.length;i++){
            g.gridx=0; g.gridy=i; form.add(labels[i], g);
            g.gridx=1; form.add(fields[i], g);
        }

        add(form, BorderLayout.EAST);

        // ===== BUTTONS =====
        JPanel btns = new JPanel();

        btnAdd = new JButton("➕ Create");
        btnUpdate = new JButton("✏ Update");
        btnDelete = new JButton("🗑 Delete");
        btnClear = new JButton("🧹 Clear");
        btnRefresh = new JButton("🔄 Refresh");
        btnDeposit = new JButton("💰 Deposit");
        btnWithdraw = new JButton("🏧 Withdraw");

        btns.add(btnAdd); btns.add(btnUpdate); btns.add(btnDelete);
        btns.add(btnDeposit); btns.add(btnWithdraw);
        btns.add(btnClear); btns.add(btnRefresh);

        add(btns, BorderLayout.SOUTH);

        // ===== EVENTS =====
        btnAdd.addActionListener(e -> addAccount());
        btnUpdate.addActionListener(e -> updateAccount());
        btnDelete.addActionListener(e -> deleteAccount());
        btnRefresh.addActionListener(e -> loadTable());
        btnClear.addActionListener(e -> clearForm());
        btnDeposit.addActionListener(e -> deposit());
        btnWithdraw.addActionListener(e -> withdraw());
        table.getSelectionModel().addListSelectionListener(e -> fillForm());
    }

    // ===== LOAD TABLE =====
    private void loadTable() {
        DefaultTableModel m = (DefaultTableModel)table.getModel();
        m.setRowCount(0);
        try(Connection c = getCon()){
            ResultSet rs = c.createStatement().executeQuery("SELECT * FROM accounts");
            while(rs.next()){
                m.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("account_no"),
                    rs.getString("holder_name"),
                    rs.getString("account_type"),
                    rs.getDouble("balance"),
                    rs.getString("phone"),
                    rs.getString("address"),
                    rs.getString("created_date")
                });
            }
        } catch(Exception e){
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ===== ADD =====
    private void addAccount() {
        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement(
                "INSERT INTO accounts(account_no,holder_name,account_type,balance,phone,address,created_date) VALUES(?,?,?,?,?,?,?)"
            );
            p.setString(1, txtAccNo.getText());
            p.setString(2, txtName.getText());
            p.setString(3, cmbType.getSelectedItem().toString());
            p.setDouble(4, Double.parseDouble(txtBalance.getText()));
            p.setString(5, txtPhone.getText());
            p.setString(6, txtAddress.getText());
            p.setDate(7, Date.valueOf(LocalDate.now()));
            p.executeUpdate();

            JOptionPane.showMessageDialog(this, "Account created!");
            loadTable();
            clearForm();
        } catch(Exception e){
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ===== UPDATE =====
    private void updateAccount() {
        int r = table.getSelectedRow();
        if(r==-1) return;

        int id = Integer.parseInt(table.getValueAt(r,0).toString());

        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement(
                "UPDATE accounts SET account_no=?,holder_name=?,account_type=?,phone=?,address=? WHERE id=?"
            );
            p.setString(1, txtAccNo.getText());
            p.setString(2, txtName.getText());
            p.setString(3, cmbType.getSelectedItem().toString());
            p.setString(4, txtPhone.getText());
            p.setString(5, txtAddress.getText());
            p.setInt(6, id);
            p.executeUpdate();

            JOptionPane.showMessageDialog(this, "Account updated!");
            loadTable();
        } catch(Exception e){
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ===== DELETE =====
    private void deleteAccount() {
        int r = table.getSelectedRow();
        if(r==-1) return;

        int id = Integer.parseInt(table.getValueAt(r,0).toString());

        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement("DELETE FROM accounts WHERE id=?");
            p.setInt(1, id);
            p.executeUpdate();

            JOptionPane.showMessageDialog(this, "Account deleted!");
            loadTable();
            clearForm();
        } catch(Exception e){
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ===== DEPOSIT =====
    private void deposit() {
        int r = table.getSelectedRow();
        if(r==-1) return;

        double amount = Double.parseDouble(JOptionPane.showInputDialog("Enter deposit amount:"));
        int id = Integer.parseInt(table.getValueAt(r,0).toString());
        double bal = Double.parseDouble(table.getValueAt(r,4).toString());

        updateBalance(id, bal + amount);
    }

    // ===== WITHDRAW =====
    private void withdraw() {
        int r = table.getSelectedRow();
        if(r==-1) return;

        double amount = Double.parseDouble(JOptionPane.showInputDialog("Enter withdraw amount:"));
        int id = Integer.parseInt(table.getValueAt(r,0).toString());
        double bal = Double.parseDouble(table.getValueAt(r,4).toString());

        if(amount > bal){
            JOptionPane.showMessageDialog(this, "Insufficient balance!");
            return;
        }

        updateBalance(id, bal - amount);
    }

    private void updateBalance(int id, double newBal) {
        try(Connection c = getCon()){
            PreparedStatement p = c.prepareStatement("UPDATE accounts SET balance=? WHERE id=?");
            p.setDouble(1, newBal);
            p.setInt(2, id);
            p.executeUpdate();

            loadTable();
        } catch(Exception e){
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ===== FORM =====
    private void fillForm() {
        int r = table.getSelectedRow(); if(r==-1) return;

        txtAccNo.setText(table.getValueAt(r,1).toString());
        txtName.setText(table.getValueAt(r,2).toString());
        cmbType.setSelectedItem(table.getValueAt(r,3).toString());
        txtBalance.setText(table.getValueAt(r,4).toString());
        txtPhone.setText(table.getValueAt(r,5).toString());
        txtAddress.setText(table.getValueAt(r,6).toString());
    }

    private void clearForm() {
        txtAccNo.setText("");
        txtName.setText("");
        txtBalance.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankManagement().setVisible(true));
    }
}

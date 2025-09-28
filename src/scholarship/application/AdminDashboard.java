/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package scholarship.application;


import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author skyeism
 */
public class AdminDashboard extends javax.swing.JFrame {

    /**
     * Creates new form AdminDashboard
     */
    public AdminDashboard() {
        initComponents();
        
        setShape(new RoundRectangle2D.Double(0, 0, 1250, 750,77, 77));
        setLocationRelativeTo(null);
        
         DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // ----------------------------------------------------------------------------------------
        

        jTable1.setFocusable(false);
        jTable1.setRowSelectionAllowed(true);
        jTable1.setColumnSelectionAllowed(false);
        jTable1.setCellSelectionEnabled(false);
        
        jTable1.setModel(model);
        
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = jTable1.getSelectedRow();
                if (selectedRow != -1) {
                    String fullName = jTable1.getValueAt(selectedRow, 0).toString();
                    Timestamp createdAt = (Timestamp) jTable1.getValueAt(selectedRow, 1);

                    String username = getUsernameFromDatabase(fullName, createdAt);

                    ApproveStudents approve = new ApproveStudents(AdminDashboard.this);
                    approve.username.setText(username);
                    approve.name.setText(fullName);
                    approve.setVisible(true);
                }
            }
        });
        
        // ----------------------------------------------------------------------------------------
        
        jScrollPane2.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane2.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane2.setViewportBorder(null);
        jScrollPane2.getViewport().setOpaque(false);
        jScrollPane2.setBorder(BorderFactory.createEmptyBorder());

        jTable2.setFocusable(false);
        jTable2.setRowSelectionAllowed(true);
        jTable2.setColumnSelectionAllowed(false);
        jTable2.setCellSelectionEnabled(false);
        
        jTable2.setModel(model);
        
        jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = jTable2.getSelectedRow();
                if (selectedRow != -1) {
                    String username = jTable2.getValueAt(selectedRow, 2).toString();
                    String fullName = jTable2.getValueAt(selectedRow, 1).toString();

                    ViewAccount acc = new ViewAccount(AdminDashboard.this, "student", null);
                    acc.name.setText(username);
                    acc.username.setText(fullName);
                    acc.prof.setVisible(false);
                    acc.setVisible(true);
                }
            }
        });
        
        // ----------------------------------------------------------------------------------------
        
        jScrollPane3.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane3.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane3.setViewportBorder(null);
        jScrollPane3.getViewport().setOpaque(false);
        jScrollPane3.setBorder(BorderFactory.createEmptyBorder());

        jTable3.setFocusable(false);
        jTable3.setRowSelectionAllowed(true);
        jTable3.setColumnSelectionAllowed(false);
        jTable3.setCellSelectionEnabled(false);

        jTable3.setModel(model);
        
        jTable3.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = jTable3.getSelectedRow();
                if (selectedRow != -1) {
                    String username = jTable3.getValueAt(selectedRow, 2).toString();
                    String fullName = jTable3.getValueAt(selectedRow, 1).toString();
                    String professorId = jTable3.getValueAt(selectedRow, 0).toString();

                    ViewAccount acc = new ViewAccount(AdminDashboard.this, "professor", professorId);
                    acc.name.setText(username);
                    acc.username.setText(fullName);
                    acc.setVisible(true);
                }
            }
        });
        
        // ----------------------------------------------------------------------------------------

        jScrollPane4.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane4.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane4.setViewportBorder(null);
        jScrollPane4.getViewport().setOpaque(false);
        jScrollPane4.setBorder(BorderFactory.createEmptyBorder());

        jTable4.setFocusable(false);
        jTable4.setRowSelectionAllowed(true);
        jTable4.setColumnSelectionAllowed(false);
        jTable4.setCellSelectionEnabled(false);

        jTable4.setModel(model);
        
        jTable4.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int selectedRow = jTable4.getSelectedRow();
                if (selectedRow != -1) {
                    String username = jTable4.getValueAt(selectedRow, 2).toString();
                    String fullName = jTable4.getValueAt(selectedRow, 1).toString();

                    ViewAccount acc = new ViewAccount(AdminDashboard.this, "registrar", null);
                    acc.username.setText(username);
                    acc.username.setText(fullName);
                    acc.setVisible(true);
                }
            }
        });

    }
    
    
    
    public void loadPendingAccounts() {
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT fullname, created_at FROM pending_accounts ORDER BY created_at DESC";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) jTable1.getModel();

            model.setRowCount(0);
            model.setColumnCount(2);

            jTable1.getColumnModel().getColumn(0).setPreferredWidth(390);
            jTable1.getColumnModel().getColumn(1).setPreferredWidth(50);

            while (rs.next()) {
                String fullName = rs.getString("fullname");
                Timestamp time = rs.getTimestamp("created_at");
                
                model.addRow(new Object[]{fullName, time});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    public void loadStudentAccounts() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT id, fullname, username FROM accounts WHERE role = 'student' ORDER BY id ASC;";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) jTable2.getModel();

            model.setRowCount(0);
            model.setColumnCount(3);

            jTable2.getColumnModel().getColumn(0).setPreferredWidth(-1000);
            jTable2.getColumnModel().getColumn(1).setPreferredWidth(280);
            jTable2.getColumnModel().getColumn(2).setPreferredWidth(60);
            

            while (rs.next()) {
                String id = rs.getString("id");
                String fullName = rs.getString("fullname");
                String username = rs.getString("username");

                model.addRow(new Object[]{id, fullName, username});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    public void loadProfessorAccounts() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT id, fullname, username FROM accounts WHERE role = 'professor' ORDER BY id ASC;";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) jTable3.getModel();

            model.setRowCount(0);
            model.setColumnCount(3);

            jTable3.getColumnModel().getColumn(0).setPreferredWidth(-1000);
            jTable3.getColumnModel().getColumn(1).setPreferredWidth(280);
            jTable3.getColumnModel().getColumn(2).setPreferredWidth(60);
            

            while (rs.next()) {
                String id = rs.getString("id");
                String fullName = rs.getString("fullname");
                String username = rs.getString("username");

                model.addRow(new Object[]{id, fullName, username});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    public void loadRegistrarAccount() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT id, fullname, username FROM accounts WHERE role = 'registrar' ORDER BY id ASC;";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) jTable4.getModel();

            model.setRowCount(0);
            model.setColumnCount(3);

            jTable4.getColumnModel().getColumn(0).setPreferredWidth(-1000);
            jTable4.getColumnModel().getColumn(1).setPreferredWidth(280);
            jTable4.getColumnModel().getColumn(2).setPreferredWidth(60);
            

            while (rs.next()) {
                String id = rs.getString("id");
                String fullName = rs.getString("fullname");
                String username = rs.getString("username");

                model.addRow(new Object[]{id, fullName, username});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    private String getUsernameFromDatabase(String fullName, Timestamp createdAt) {
        String username = null;
        String sql = "SELECT username FROM pending_accounts WHERE fullname = ? AND created_at = ?";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/kipsima", "skye", "admin"); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fullName);
            stmt.setTimestamp(2, createdAt);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                username = rs.getString("username");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return username;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        container = new javax.swing.JPanel();
        dashboard = new javax.swing.JPanel();
        btn71 = new javax.swing.JButton();
        btn28 = new javax.swing.JButton();
        btn = new javax.swing.JButton();
        line1 = new javax.swing.JLabel();
        line = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        accounts = new javax.swing.JPanel();
        btn14 = new javax.swing.JButton();
        btn5 = new javax.swing.JButton();
        btn4 = new javax.swing.JButton();
        btn1 = new javax.swing.JButton();
        btn29 = new javax.swing.JButton();
        btn72 = new javax.swing.JButton();
        line25 = new javax.swing.JLabel();
        line26 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        viewAccounts = new javax.swing.JPanel();
        btn69 = new javax.swing.JButton();
        btn70 = new javax.swing.JButton();
        btn8 = new javax.swing.JButton();
        btn6 = new javax.swing.JButton();
        btn7 = new javax.swing.JButton();
        btn30 = new javax.swing.JButton();
        btn73 = new javax.swing.JButton();
        line27 = new javax.swing.JLabel();
        line28 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        viewProfessor = new javax.swing.JPanel();
        btn59 = new javax.swing.JButton();
        btn61 = new javax.swing.JButton();
        btn62 = new javax.swing.JButton();
        btn63 = new javax.swing.JButton();
        btn74 = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        line29 = new javax.swing.JLabel();
        line30 = new javax.swing.JLabel();
        line8 = new javax.swing.JLabel();
        viewRegistrar = new javax.swing.JPanel();
        btn64 = new javax.swing.JButton();
        btn66 = new javax.swing.JButton();
        btn67 = new javax.swing.JButton();
        btn68 = new javax.swing.JButton();
        btn75 = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        line31 = new javax.swing.JLabel();
        line32 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        viewStudents = new javax.swing.JPanel();
        btn58 = new javax.swing.JButton();
        btn10 = new javax.swing.JButton();
        btn9 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        btn31 = new javax.swing.JButton();
        btn76 = new javax.swing.JButton();
        line33 = new javax.swing.JLabel();
        line34 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        createAccounts = new javax.swing.JPanel();
        btn15 = new javax.swing.JButton();
        btn11 = new javax.swing.JButton();
        btn12 = new javax.swing.JButton();
        btn13 = new javax.swing.JButton();
        btn32 = new javax.swing.JButton();
        btn77 = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        createProfessor = new javax.swing.JPanel();
        btn18 = new javax.swing.JButton();
        btn17 = new javax.swing.JButton();
        btn16 = new javax.swing.JButton();
        btn33 = new javax.swing.JButton();
        profUser = new javax.swing.JTextField();
        profName = new javax.swing.JTextField();
        btn52 = new javax.swing.JButton();
        btn53 = new javax.swing.JButton();
        btn54 = new javax.swing.JButton();
        btn78 = new javax.swing.JButton();
        line35 = new javax.swing.JLabel();
        line36 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        createRegistrar = new javax.swing.JPanel();
        btn19 = new javax.swing.JButton();
        btn20 = new javax.swing.JButton();
        btn21 = new javax.swing.JButton();
        btn34 = new javax.swing.JButton();
        regName = new javax.swing.JTextField();
        regUser = new javax.swing.JTextField();
        btn55 = new javax.swing.JButton();
        btn56 = new javax.swing.JButton();
        btn57 = new javax.swing.JButton();
        btn79 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        pendingAccounts = new javax.swing.JPanel();
        btn3 = new javax.swing.JButton();
        btn2 = new javax.swing.JButton();
        btn38 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btn80 = new javax.swing.JButton();
        line37 = new javax.swing.JLabel();
        line38 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        settings = new javax.swing.JPanel();
        btn24 = new javax.swing.JButton();
        btn22 = new javax.swing.JButton();
        btn23 = new javax.swing.JButton();
        btn82 = new javax.swing.JButton();
        line39 = new javax.swing.JLabel();
        line40 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        changePass = new javax.swing.JPanel();
        newPass1 = new javax.swing.JPasswordField();
        newPass = new javax.swing.JPasswordField();
        currentPass = new javax.swing.JPasswordField();
        btn36 = new javax.swing.JButton();
        btn37 = new javax.swing.JButton();
        btn35 = new javax.swing.JButton();
        btn25 = new javax.swing.JButton();
        btn26 = new javax.swing.JButton();
        btn27 = new javax.swing.JButton();
        btn83 = new javax.swing.JButton();
        line41 = new javax.swing.JLabel();
        line42 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(1250, 750));
        setMinimumSize(new java.awt.Dimension(1250, 750));
        setUndecorated(true);
        setResizable(false);

        container.setLayout(new java.awt.CardLayout());

        dashboard.setLayout(null);

        btn71.setBackground(new Color(0,0,0,0));
        btn71.setBorder(null);
        btn71.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn71.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn71ActionPerformed(evt);
            }
        });
        dashboard.add(btn71);
        btn71.setBounds(1130, 40, 60, 60);

        btn28.setBackground(new Color(0,0,0,0));
        btn28.setBorder(null);
        btn28.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn28ActionPerformed(evt);
            }
        });
        dashboard.add(btn28);
        btn28.setBounds(60, 290, 270, 80);

        btn.setBackground(new Color(0,0,0,0));
        btn.setBorder(null);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActionPerformed(evt);
            }
        });
        dashboard.add(btn);
        btn.setBounds(60, 190, 270, 80);

        line1.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line1.setForeground(new java.awt.Color(239, 142, 152));
        line1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line1.setText("ADMIN");
        dashboard.add(line1);
        line1.setBounds(80, 587, 210, 60);

        line.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line.setForeground(new java.awt.Color(239, 142, 152));
        line.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line.setText("__________");
        dashboard.add(line);
        line.setBounds(80, 560, 210, 60);

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it dashboard.png"))); // NOI18N
        dashboard.add(jLabel2);
        jLabel2.setBounds(0, 0, 1250, 750);

        container.add(dashboard, "dashboard");

        accounts.setLayout(null);

        btn14.setBackground(new Color(0,0,0,0));
        btn14.setBorder(null);
        btn14.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn14ActionPerformed(evt);
            }
        });
        accounts.add(btn14);
        btn14.setBounds(410, 410, 740, 140);

        btn5.setBackground(new Color(0,0,0,0));
        btn5.setBorder(null);
        btn5.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn5ActionPerformed(evt);
            }
        });
        accounts.add(btn5);
        btn5.setBounds(410, 250, 740, 140);

        btn4.setBackground(new Color(0,0,0,0));
        btn4.setBorder(null);
        btn4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn4ActionPerformed(evt);
            }
        });
        accounts.add(btn4);
        btn4.setBounds(410, 580, 740, 140);

        btn1.setBackground(new Color(0,0,0,0));
        btn1.setBorder(null);
        btn1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn1ActionPerformed(evt);
            }
        });
        accounts.add(btn1);
        btn1.setBounds(60, 190, 270, 80);

        btn29.setBackground(new Color(0,0,0,0));
        btn29.setBorder(null);
        btn29.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn29.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn29ActionPerformed(evt);
            }
        });
        accounts.add(btn29);
        btn29.setBounds(60, 290, 270, 80);

        btn72.setBackground(new Color(0,0,0,0));
        btn72.setBorder(null);
        btn72.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn72.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn72ActionPerformed(evt);
            }
        });
        accounts.add(btn72);
        btn72.setBounds(1130, 40, 60, 60);

        line25.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line25.setForeground(new java.awt.Color(239, 142, 152));
        line25.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line25.setText("ADMIN");
        accounts.add(line25);
        line25.setBounds(80, 587, 210, 60);

        line26.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line26.setForeground(new java.awt.Color(239, 142, 152));
        line26.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line26.setText("__________");
        accounts.add(line26);
        line26.setBounds(80, 560, 210, 60);

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it accounts.png"))); // NOI18N
        accounts.add(jLabel1);
        jLabel1.setBounds(0, 0, 1250, 750);

        container.add(accounts, "accounts");

        viewAccounts.setLayout(null);

        btn69.setBackground(new Color(0,0,0,0));
        btn69.setBorder(null);
        btn69.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn69.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn69ActionPerformed(evt);
            }
        });
        viewAccounts.add(btn69);
        btn69.setBounds(410, 250, 740, 140);

        btn70.setBackground(new Color(0,0,0,0));
        btn70.setBorder(null);
        btn70.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn70.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn70ActionPerformed(evt);
            }
        });
        viewAccounts.add(btn70);
        btn70.setBounds(410, 410, 740, 140);

        btn8.setBackground(new Color(0,0,0,0));
        btn8.setBorder(null);
        btn8.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn8ActionPerformed(evt);
            }
        });
        viewAccounts.add(btn8);
        btn8.setBounds(410, 580, 730, 140);

        btn6.setBackground(new Color(0,0,0,0));
        btn6.setBorder(null);
        btn6.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn6ActionPerformed(evt);
            }
        });
        viewAccounts.add(btn6);
        btn6.setBounds(60, 190, 270, 80);

        btn7.setBackground(new Color(0,0,0,0));
        btn7.setBorder(null);
        btn7.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn7ActionPerformed(evt);
            }
        });
        viewAccounts.add(btn7);
        btn7.setBounds(480, 190, 100, 20);

        btn30.setBackground(new Color(0,0,0,0));
        btn30.setBorder(null);
        btn30.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn30.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn30ActionPerformed(evt);
            }
        });
        viewAccounts.add(btn30);
        btn30.setBounds(60, 290, 270, 80);

        btn73.setBackground(new Color(0,0,0,0));
        btn73.setBorder(null);
        btn73.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn73.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn73ActionPerformed(evt);
            }
        });
        viewAccounts.add(btn73);
        btn73.setBounds(1130, 40, 60, 60);

        line27.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line27.setForeground(new java.awt.Color(239, 142, 152));
        line27.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line27.setText("ADMIN");
        viewAccounts.add(line27);
        line27.setBounds(80, 587, 210, 60);

        line28.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line28.setForeground(new java.awt.Color(239, 142, 152));
        line28.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line28.setText("__________");
        viewAccounts.add(line28);
        line28.setBounds(80, 560, 210, 60);

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it view accounts.png"))); // NOI18N
        viewAccounts.add(jLabel4);
        jLabel4.setBounds(0, 0, 1250, 750);

        container.add(viewAccounts, "view accounts");

        viewProfessor.setLayout(null);

        btn59.setBackground(new Color(0,0,0,0));
        btn59.setBorder(null);
        btn59.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn59.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn59ActionPerformed(evt);
            }
        });
        viewProfessor.add(btn59);
        btn59.setBounds(60, 290, 270, 80);

        btn61.setBackground(new Color(0,0,0,0));
        btn61.setBorder(null);
        btn61.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn61.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn61ActionPerformed(evt);
            }
        });
        viewProfessor.add(btn61);
        btn61.setBounds(60, 190, 270, 80);

        btn62.setBackground(new Color(0,0,0,0));
        btn62.setBorder(null);
        btn62.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn62.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn62ActionPerformed(evt);
            }
        });
        viewProfessor.add(btn62);
        btn62.setBounds(480, 190, 100, 20);

        btn63.setBackground(new Color(0,0,0,0));
        btn63.setBorder(null);
        btn63.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn63.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn63ActionPerformed(evt);
            }
        });
        viewProfessor.add(btn63);
        btn63.setBounds(610, 190, 160, 20);

        btn74.setBackground(new Color(0,0,0,0));
        btn74.setBorder(null);
        btn74.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn74.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn74ActionPerformed(evt);
            }
        });
        viewProfessor.add(btn74);
        btn74.setBounds(1130, 40, 60, 60);

        jScrollPane3.setBackground(new Color(0,0,0,0));
        jScrollPane3.setBorder(null);
        jScrollPane3.setForeground(new java.awt.Color(189, 95, 108));
        jScrollPane3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane3.setOpaque(false);

        jTable3.setBackground(new java.awt.Color(255, 250, 251));
        jTable3.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        jTable3.setForeground(new java.awt.Color(189, 95, 108));
        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable3.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jTable3.setGridColor(new Color(0,0,0,0));
        jTable3.setRowHeight(30);
        jTable3.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable3.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable3.setShowGrid(true);
        jTable3.setTableHeader(null);
        jScrollPane3.setViewportView(jTable3);

        viewProfessor.add(jScrollPane3);
        jScrollPane3.setBounds(420, 310, 750, 400);

        line29.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line29.setForeground(new java.awt.Color(239, 142, 152));
        line29.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line29.setText("ADMIN");
        viewProfessor.add(line29);
        line29.setBounds(80, 587, 210, 60);

        line30.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line30.setForeground(new java.awt.Color(239, 142, 152));
        line30.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line30.setText("__________");
        viewProfessor.add(line30);
        line30.setBounds(80, 560, 210, 60);

        line8.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line8.setForeground(new java.awt.Color(231, 131, 141));
        line8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it view accounts registrars.png"))); // NOI18N
        viewProfessor.add(line8);
        line8.setBounds(0, 0, 1250, 750);

        container.add(viewProfessor, "view professor");

        viewRegistrar.setLayout(null);

        btn64.setBackground(new Color(0,0,0,0));
        btn64.setBorder(null);
        btn64.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn64.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn64ActionPerformed(evt);
            }
        });
        viewRegistrar.add(btn64);
        btn64.setBounds(60, 290, 270, 80);

        btn66.setBackground(new Color(0,0,0,0));
        btn66.setBorder(null);
        btn66.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn66.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn66ActionPerformed(evt);
            }
        });
        viewRegistrar.add(btn66);
        btn66.setBounds(60, 190, 270, 80);

        btn67.setBackground(new Color(0,0,0,0));
        btn67.setBorder(null);
        btn67.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn67.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn67ActionPerformed(evt);
            }
        });
        viewRegistrar.add(btn67);
        btn67.setBounds(480, 190, 100, 20);

        btn68.setBackground(new Color(0,0,0,0));
        btn68.setBorder(null);
        btn68.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn68.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn68ActionPerformed(evt);
            }
        });
        viewRegistrar.add(btn68);
        btn68.setBounds(610, 190, 160, 20);

        btn75.setBackground(new Color(0,0,0,0));
        btn75.setBorder(null);
        btn75.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn75.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn75ActionPerformed(evt);
            }
        });
        viewRegistrar.add(btn75);
        btn75.setBounds(1130, 40, 60, 60);

        jScrollPane4.setBackground(new Color(0,0,0,0));
        jScrollPane4.setBorder(null);
        jScrollPane4.setForeground(new java.awt.Color(189, 95, 108));
        jScrollPane4.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane4.setOpaque(false);

        jTable4.setBackground(new java.awt.Color(255, 250, 251));
        jTable4.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        jTable4.setForeground(new java.awt.Color(189, 95, 108));
        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jTable4.setGridColor(new Color(0,0,0,0));
        jTable4.setRowHeight(30);
        jTable4.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable4.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable4.setShowGrid(true);
        jTable4.setTableHeader(null);
        jScrollPane4.setViewportView(jTable4);

        viewRegistrar.add(jScrollPane4);
        jScrollPane4.setBounds(420, 310, 750, 400);

        line31.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line31.setForeground(new java.awt.Color(239, 142, 152));
        line31.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line31.setText("ADMIN");
        viewRegistrar.add(line31);
        line31.setBounds(80, 587, 210, 60);

        line32.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line32.setForeground(new java.awt.Color(239, 142, 152));
        line32.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line32.setText("__________");
        viewRegistrar.add(line32);
        line32.setBounds(80, 560, 210, 60);

        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it view accounts registrars.png"))); // NOI18N
        jLabel13.setText("jLabel13");
        viewRegistrar.add(jLabel13);
        jLabel13.setBounds(0, 0, 1250, 750);

        container.add(viewRegistrar, "view registrar");

        viewStudents.setLayout(null);

        btn58.setBackground(new Color(0,0,0,0));
        btn58.setBorder(null);
        btn58.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn58.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn58ActionPerformed(evt);
            }
        });
        viewStudents.add(btn58);
        btn58.setBounds(610, 190, 160, 20);

        btn10.setBackground(new Color(0,0,0,0));
        btn10.setBorder(null);
        btn10.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn10ActionPerformed(evt);
            }
        });
        viewStudents.add(btn10);
        btn10.setBounds(480, 190, 100, 20);

        btn9.setBackground(new Color(0,0,0,0));
        btn9.setBorder(null);
        btn9.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn9ActionPerformed(evt);
            }
        });
        viewStudents.add(btn9);
        btn9.setBounds(60, 190, 270, 80);

        jScrollPane2.setBackground(new Color(0,0,0,0));
        jScrollPane2.setBorder(null);
        jScrollPane2.setForeground(new java.awt.Color(189, 95, 108));
        jScrollPane2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane2.setOpaque(false);

        jTable2.setBackground(new java.awt.Color(255, 250, 251));
        jTable2.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        jTable2.setForeground(new java.awt.Color(189, 95, 108));
        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jTable2.setGridColor(new Color(0,0,0,0));
        jTable2.setRowHeight(30);
        jTable2.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable2.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable2.setShowGrid(true);
        jTable2.setTableHeader(null);
        jScrollPane2.setViewportView(jTable2);

        viewStudents.add(jScrollPane2);
        jScrollPane2.setBounds(420, 310, 750, 400);

        btn31.setBackground(new Color(0,0,0,0));
        btn31.setBorder(null);
        btn31.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn31.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn31ActionPerformed(evt);
            }
        });
        viewStudents.add(btn31);
        btn31.setBounds(60, 290, 270, 80);

        btn76.setBackground(new Color(0,0,0,0));
        btn76.setBorder(null);
        btn76.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn76.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn76ActionPerformed(evt);
            }
        });
        viewStudents.add(btn76);
        btn76.setBounds(1130, 40, 60, 60);

        line33.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line33.setForeground(new java.awt.Color(239, 142, 152));
        line33.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line33.setText("ADMIN");
        viewStudents.add(line33);
        line33.setBounds(80, 587, 210, 60);

        line34.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line34.setForeground(new java.awt.Color(239, 142, 152));
        line34.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line34.setText("__________");
        viewStudents.add(line34);
        line34.setBounds(80, 560, 210, 60);

        jLabel5.setForeground(new java.awt.Color(0, 0, 0));
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it view accounts students.png"))); // NOI18N
        jLabel5.setText("ASDSADSADSADSADSAA");
        viewStudents.add(jLabel5);
        jLabel5.setBounds(0, 0, 1250, 750);

        container.add(viewStudents, "view students");

        createAccounts.setLayout(null);

        btn15.setBackground(new Color(0,0,0,0));
        btn15.setBorder(null);
        btn15.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn15ActionPerformed(evt);
            }
        });
        createAccounts.add(btn15);
        btn15.setBounds(410, 410, 730, 140);

        btn11.setBackground(new Color(0,0,0,0));
        btn11.setBorder(null);
        btn11.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn11ActionPerformed(evt);
            }
        });
        createAccounts.add(btn11);
        btn11.setBounds(410, 250, 730, 140);

        btn12.setBackground(new Color(0,0,0,0));
        btn12.setBorder(null);
        btn12.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn12ActionPerformed(evt);
            }
        });
        createAccounts.add(btn12);
        btn12.setBounds(480, 190, 100, 20);

        btn13.setBackground(new Color(0,0,0,0));
        btn13.setBorder(null);
        btn13.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn13ActionPerformed(evt);
            }
        });
        createAccounts.add(btn13);
        btn13.setBounds(60, 190, 270, 80);

        btn32.setBackground(new Color(0,0,0,0));
        btn32.setBorder(null);
        btn32.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn32.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn32ActionPerformed(evt);
            }
        });
        createAccounts.add(btn32);
        btn32.setBounds(60, 290, 270, 80);

        btn77.setBackground(new Color(0,0,0,0));
        btn77.setBorder(null);
        btn77.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn77.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn77ActionPerformed(evt);
            }
        });
        createAccounts.add(btn77);
        btn77.setBounds(1130, 40, 60, 60);

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it create accounts.png"))); // NOI18N
        jLabel6.setText("jLabel6");
        createAccounts.add(jLabel6);
        jLabel6.setBounds(0, 0, 1250, 750);

        container.add(createAccounts, "create accounts");

        createProfessor.setLayout(null);

        btn18.setBackground(new Color(0,0,0,0));
        btn18.setBorder(null);
        btn18.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn18ActionPerformed(evt);
            }
        });
        createProfessor.add(btn18);
        btn18.setBounds(610, 190, 180, 20);

        btn17.setBackground(new Color(0,0,0,0));
        btn17.setBorder(null);
        btn17.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn17ActionPerformed(evt);
            }
        });
        createProfessor.add(btn17);
        btn17.setBounds(480, 190, 100, 20);

        btn16.setBackground(new Color(0,0,0,0));
        btn16.setBorder(null);
        btn16.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn16ActionPerformed(evt);
            }
        });
        createProfessor.add(btn16);
        btn16.setBounds(60, 190, 270, 80);

        btn33.setBackground(new Color(0,0,0,0));
        btn33.setBorder(null);
        btn33.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn33.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn33ActionPerformed(evt);
            }
        });
        createProfessor.add(btn33);
        btn33.setBounds(60, 280, 270, 80);

        profUser.setBackground(new Color(0,0,0,0));
        profUser.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        profUser.setBorder(null);
        profUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                profUserActionPerformed(evt);
            }
        });
        createProfessor.add(profUser);
        profUser.setBounds(450, 510, 420, 60);

        profName.setBackground(new Color(0,0,0,0));
        profName.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        profName.setBorder(null);
        profName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                profNameActionPerformed(evt);
            }
        });
        createProfessor.add(profName);
        profName.setBounds(450, 410, 420, 60);

        btn52.setBackground(new Color(0,0,0,0));
        btn52.setBorder(null);
        btn52.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn52.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn52ActionPerformed(evt);
            }
        });
        createProfessor.add(btn52);
        btn52.setBounds(920, 390, 180, 50);

        btn53.setBackground(new Color(0,0,0,0));
        btn53.setBorder(null);
        btn53.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn53.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn53ActionPerformed(evt);
            }
        });
        createProfessor.add(btn53);
        btn53.setBounds(920, 463, 180, 50);

        btn54.setBackground(new Color(0,0,0,0));
        btn54.setBorder(null);
        btn54.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn54.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn54ActionPerformed(evt);
            }
        });
        createProfessor.add(btn54);
        btn54.setBounds(920, 540, 180, 50);

        btn78.setBackground(new Color(0,0,0,0));
        btn78.setBorder(null);
        btn78.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn78.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn78ActionPerformed(evt);
            }
        });
        createProfessor.add(btn78);
        btn78.setBounds(1130, 40, 60, 60);

        line35.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line35.setForeground(new java.awt.Color(239, 142, 152));
        line35.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line35.setText("ADMIN");
        createProfessor.add(line35);
        line35.setBounds(80, 587, 210, 60);

        line36.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line36.setForeground(new java.awt.Color(239, 142, 152));
        line36.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line36.setText("__________");
        createProfessor.add(line36);
        line36.setBounds(80, 560, 210, 60);

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it create professor.png"))); // NOI18N
        jLabel7.setText("jLabel7");
        createProfessor.add(jLabel7);
        jLabel7.setBounds(0, 0, 1250, 750);

        container.add(createProfessor, "create professor");

        createRegistrar.setLayout(null);

        btn19.setBackground(new Color(0,0,0,0));
        btn19.setBorder(null);
        btn19.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn19ActionPerformed(evt);
            }
        });
        createRegistrar.add(btn19);
        btn19.setBounds(610, 190, 180, 20);

        btn20.setBackground(new Color(0,0,0,0));
        btn20.setBorder(null);
        btn20.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn20ActionPerformed(evt);
            }
        });
        createRegistrar.add(btn20);
        btn20.setBounds(480, 190, 100, 20);

        btn21.setBackground(new Color(0,0,0,0));
        btn21.setBorder(null);
        btn21.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn21ActionPerformed(evt);
            }
        });
        createRegistrar.add(btn21);
        btn21.setBounds(60, 190, 270, 80);

        btn34.setBackground(new Color(0,0,0,0));
        btn34.setBorder(null);
        btn34.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn34.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn34ActionPerformed(evt);
            }
        });
        createRegistrar.add(btn34);
        btn34.setBounds(60, 290, 270, 80);

        regName.setBackground(new Color(0,0,0,0));
        regName.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        regName.setBorder(null);
        regName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                regNameActionPerformed(evt);
            }
        });
        createRegistrar.add(regName);
        regName.setBounds(450, 410, 420, 60);

        regUser.setBackground(new Color(0,0,0,0));
        regUser.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        regUser.setBorder(null);
        regUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                regUserActionPerformed(evt);
            }
        });
        createRegistrar.add(regUser);
        regUser.setBounds(450, 510, 420, 60);

        btn55.setBackground(new Color(0,0,0,0));
        btn55.setBorder(null);
        btn55.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn55.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn55ActionPerformed(evt);
            }
        });
        createRegistrar.add(btn55);
        btn55.setBounds(920, 390, 190, 50);

        btn56.setBackground(new Color(0,0,0,0));
        btn56.setBorder(null);
        btn56.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn56.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn56ActionPerformed(evt);
            }
        });
        createRegistrar.add(btn56);
        btn56.setBounds(920, 463, 190, 50);

        btn57.setBackground(new Color(0,0,0,0));
        btn57.setBorder(null);
        btn57.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn57.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn57ActionPerformed(evt);
            }
        });
        createRegistrar.add(btn57);
        btn57.setBounds(920, 540, 190, 50);

        btn79.setBackground(new Color(0,0,0,0));
        btn79.setBorder(null);
        btn79.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn79.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn79ActionPerformed(evt);
            }
        });
        createRegistrar.add(btn79);
        btn79.setBounds(1130, 40, 60, 60);

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it create registrar.png"))); // NOI18N
        jLabel8.setText("jLabel8");
        createRegistrar.add(jLabel8);
        jLabel8.setBounds(0, 0, 1250, 750);

        container.add(createRegistrar, "create registrar");

        pendingAccounts.setLayout(null);

        btn3.setBackground(new Color(0,0,0,0));
        btn3.setBorder(null);
        btn3.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn3ActionPerformed(evt);
            }
        });
        pendingAccounts.add(btn3);
        btn3.setBounds(480, 190, 100, 20);

        btn2.setBackground(new Color(0,0,0,0));
        btn2.setBorder(null);
        btn2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn2ActionPerformed(evt);
            }
        });
        pendingAccounts.add(btn2);
        btn2.setBounds(60, 190, 270, 80);

        btn38.setBackground(new Color(0,0,0,0));
        btn38.setBorder(null);
        btn38.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn38.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn38ActionPerformed(evt);
            }
        });
        pendingAccounts.add(btn38);
        btn38.setBounds(60, 290, 270, 80);

        jScrollPane1.setBackground(new Color(0,0,0,0));
        jScrollPane1.setBorder(null);
        jScrollPane1.setForeground(new java.awt.Color(189, 95, 108));
        jScrollPane1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane1.setOpaque(false);

        jTable1.setBackground(new java.awt.Color(255, 250, 251));
        jTable1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        jTable1.setForeground(new java.awt.Color(189, 95, 108));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jTable1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jTable1.setGridColor(new Color(0,0,0,0));
        jTable1.setRowHeight(30);
        jTable1.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable1.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable1.setShowGrid(true);
        jTable1.setTableHeader(null);
        jScrollPane1.setViewportView(jTable1);

        pendingAccounts.add(jScrollPane1);
        jScrollPane1.setBounds(420, 310, 750, 400);

        btn80.setBackground(new Color(0,0,0,0));
        btn80.setBorder(null);
        btn80.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn80.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn80ActionPerformed(evt);
            }
        });
        pendingAccounts.add(btn80);
        btn80.setBounds(1130, 40, 60, 60);

        line37.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line37.setForeground(new java.awt.Color(239, 142, 152));
        line37.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line37.setText("ADMIN");
        pendingAccounts.add(line37);
        line37.setBounds(80, 587, 210, 60);

        line38.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line38.setForeground(new java.awt.Color(239, 142, 152));
        line38.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line38.setText("__________");
        pendingAccounts.add(line38);
        line38.setBounds(80, 560, 210, 60);

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it approve student.png"))); // NOI18N
        pendingAccounts.add(jLabel3);
        jLabel3.setBounds(0, 0, 1250, 750);

        container.add(pendingAccounts, "pending accounts");

        settings.setLayout(null);

        btn24.setBackground(new Color(0,0,0,0));
        btn24.setBorder(null);
        btn24.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn24ActionPerformed(evt);
            }
        });
        settings.add(btn24);
        btn24.setBounds(60, 290, 270, 80);

        btn22.setBackground(new Color(0,0,0,0));
        btn22.setBorder(null);
        btn22.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn22ActionPerformed(evt);
            }
        });
        settings.add(btn22);
        btn22.setBounds(60, 190, 270, 80);

        btn23.setBackground(new Color(0,0,0,0));
        btn23.setBorder(null);
        btn23.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn23ActionPerformed(evt);
            }
        });
        settings.add(btn23);
        btn23.setBounds(410, 250, 730, 140);

        btn82.setBackground(new Color(0,0,0,0));
        btn82.setBorder(null);
        btn82.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn82.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn82ActionPerformed(evt);
            }
        });
        settings.add(btn82);
        btn82.setBounds(1130, 40, 60, 60);

        line39.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line39.setForeground(new java.awt.Color(239, 142, 152));
        line39.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line39.setText("ADMIN");
        settings.add(line39);
        line39.setBounds(80, 587, 210, 60);

        line40.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line40.setForeground(new java.awt.Color(239, 142, 152));
        line40.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line40.setText("__________");
        settings.add(line40);
        line40.setBounds(80, 560, 210, 60);

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it settings.png"))); // NOI18N
        jLabel9.setText("jLabel9");
        settings.add(jLabel9);
        jLabel9.setBounds(0, 0, 1250, 750);

        container.add(settings, "settings");

        changePass.setLayout(null);

        newPass1.setBackground(new Color(0,0,0,0));
        newPass1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        newPass1.setBorder(null);
        changePass.add(newPass1);
        newPass1.setBounds(450, 590, 410, 60);

        newPass.setBackground(new Color(0,0,0,0));
        newPass.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        newPass.setBorder(null);
        changePass.add(newPass);
        newPass.setBounds(450, 490, 410, 60);

        currentPass.setBackground(new Color(0,0,0,0));
        currentPass.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        currentPass.setBorder(null);
        changePass.add(currentPass);
        currentPass.setBounds(450, 390, 410, 60);

        btn36.setBackground(new Color(0,0,0,0));
        btn36.setBorder(null);
        btn36.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn36.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn36ActionPerformed(evt);
            }
        });
        changePass.add(btn36);
        btn36.setBounds(920, 495, 190, 50);

        btn37.setBackground(new Color(0,0,0,0));
        btn37.setBorder(null);
        btn37.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn37.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn37ActionPerformed(evt);
            }
        });
        changePass.add(btn37);
        btn37.setBounds(920, 570, 190, 50);

        btn35.setBackground(new Color(0,0,0,0));
        btn35.setBorder(null);
        btn35.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn35.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn35ActionPerformed(evt);
            }
        });
        changePass.add(btn35);
        btn35.setBounds(920, 420, 190, 50);

        btn25.setBackground(new Color(0,0,0,0));
        btn25.setBorder(null);
        btn25.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn25.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn25ActionPerformed(evt);
            }
        });
        changePass.add(btn25);
        btn25.setBounds(60, 290, 270, 80);

        btn26.setBackground(new Color(0,0,0,0));
        btn26.setBorder(null);
        btn26.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn26.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn26ActionPerformed(evt);
            }
        });
        changePass.add(btn26);
        btn26.setBounds(60, 190, 270, 80);

        btn27.setBackground(new Color(0,0,0,0));
        btn27.setBorder(null);
        btn27.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn27.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn27ActionPerformed(evt);
            }
        });
        changePass.add(btn27);
        btn27.setBounds(480, 190, 100, 20);

        btn83.setBackground(new Color(0,0,0,0));
        btn83.setBorder(null);
        btn83.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn83.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn83ActionPerformed(evt);
            }
        });
        changePass.add(btn83);
        btn83.setBounds(1130, 40, 60, 60);

        line41.setFont(new java.awt.Font("Poppins Black", 1, 30)); // NOI18N
        line41.setForeground(new java.awt.Color(239, 142, 152));
        line41.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line41.setText("ADMIN");
        changePass.add(line41);
        line41.setBounds(80, 587, 210, 60);

        line42.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line42.setForeground(new java.awt.Color(239, 142, 152));
        line42.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line42.setText("__________");
        changePass.add(line42);
        line42.setBounds(80, 560, 210, 60);

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it change pass.png"))); // NOI18N
        jLabel10.setText("jLabel10");
        changePass.add(jLabel10);
        jLabel10.setBounds(0, 0, 1250, 750);

        container.add(changePass, "change pass");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(container, javax.swing.GroupLayout.DEFAULT_SIZE, 1250, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(container, javax.swing.GroupLayout.DEFAULT_SIZE, 750, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btnActionPerformed

    private void btn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn1ActionPerformed
        //keep empty
    }//GEN-LAST:event_btn1ActionPerformed

    private void btn2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn2ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn2ActionPerformed

    private void btn3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn3ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn3ActionPerformed

    private void btn4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn4ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "pending accounts");
        loadPendingAccounts();
    }//GEN-LAST:event_btn4ActionPerformed

    private void btn5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn5ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "view accounts");
    }//GEN-LAST:event_btn5ActionPerformed

    private void btn6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn6ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn6ActionPerformed

    private void btn7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn7ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn7ActionPerformed

    private void btn8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn8ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "view students");
        loadStudentAccounts();
    }//GEN-LAST:event_btn8ActionPerformed

    private void btn9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn9ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn9ActionPerformed

    private void btn10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn10ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn10ActionPerformed

    private void btn11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn11ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "create professor");
    }//GEN-LAST:event_btn11ActionPerformed

    private void btn12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn12ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn12ActionPerformed

    private void btn13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn13ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn13ActionPerformed

    private void btn14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn14ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "create accounts");
    }//GEN-LAST:event_btn14ActionPerformed

    private void btn15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn15ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "create registrar");
    }//GEN-LAST:event_btn15ActionPerformed

    private void btn16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn16ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn16ActionPerformed

    private void btn17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn17ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn17ActionPerformed

    private void btn18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn18ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "create accounts");
    }//GEN-LAST:event_btn18ActionPerformed

    private void btn19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn19ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "create accounts");
    }//GEN-LAST:event_btn19ActionPerformed

    private void btn20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn20ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn20ActionPerformed

    private void btn21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn21ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn21ActionPerformed

    private void btn22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn22ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn22ActionPerformed

    private void btn23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn23ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "change pass");
    }//GEN-LAST:event_btn23ActionPerformed

    private void btn24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn24ActionPerformed
        // keep empty
    }//GEN-LAST:event_btn24ActionPerformed

    private void btn25ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn25ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn25ActionPerformed

    private void btn26ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn26ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn26ActionPerformed

    private void btn27ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn27ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn27ActionPerformed

    private void btn28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn28ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn28ActionPerformed

    private void btn29ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn29ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn29ActionPerformed

    private void btn30ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn30ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn30ActionPerformed

    private void btn31ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn31ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn31ActionPerformed

    private void btn32ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn32ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn32ActionPerformed

    private void btn33ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn33ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn33ActionPerformed

    private void btn34ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn34ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn34ActionPerformed

    private void btn35ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn35ActionPerformed
        String currentPassword = new String(currentPass.getPassword());
        String newPassword = new String(newPass.getPassword());
        String confirmNewPassword = new String(newPass1.getPassword());

        if (currentPassword.length() == 0 || newPassword.length() == 0 || confirmNewPassword.length() == 0) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            currentPass.setText(null);
            newPass.setText(null);
            newPass1.setText(null);
            return;
        }
        
        if (!newPassword.equals(confirmNewPassword)) {
            JOptionPane.showMessageDialog(this, "New password doesn't match.");
            currentPass.setText(null);
            newPass.setText(null);
            newPass1.setText(null);
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {
            
            String select = "SELECT password FROM accounts WHERE role = 'admin'";
            PreparedStatement checkPassPst = conn.prepareStatement(select);

            ResultSet rs = checkPassPst.executeQuery();

            if (rs.next()) {
                String databasePassword = rs.getString("password");

                if (!currentPassword.equals(databasePassword)) {
                    JOptionPane.showMessageDialog(this, "The current password you entered is incorrect.");
                    currentPass.setText(null);
                    newPass.setText(null);
                    newPass1.setText(null);
                    return; 
                }
            } else {
                JOptionPane.showMessageDialog(this, "Admin account not found.", "Error", JOptionPane.ERROR_MESSAGE);
                currentPass.setText(null);
                newPass.setText(null);
                newPass1.setText(null);
                return;
            }

            String update = "UPDATE accounts SET password = ? WHERE role = 'admin'";
            PreparedStatement updatePst = conn.prepareStatement(update);

            updatePst.setString(1, newPassword); 

            int rowsAffected = updatePst.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Admin password has been changed successfully!");
                currentPass.setText(null);
                newPass.setText(null);
                newPass1.setText(null);
            } else {
                JOptionPane.showMessageDialog(this, "Could not change password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }    
    }//GEN-LAST:event_btn35ActionPerformed

    
    private void btn36ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn36ActionPerformed
        // TODO add your handling code here:
        currentPass.setText(null);
        newPass.setText(null);
        newPass1.setText(null);
    }//GEN-LAST:event_btn36ActionPerformed

    private void btn37ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn37ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn37ActionPerformed

    private void btn38ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn38ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn38ActionPerformed

    private void profNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_profNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_profNameActionPerformed

    private void profUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_profUserActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_profUserActionPerformed

    private void btn52ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn52ActionPerformed
        // TODO add your handling code here:
        if (profUser.getText().trim().isEmpty() || profName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        String username = profUser.getText().trim();
        String fullName = profName.getText().trim();

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            // Check if username exists in either accounts or pending_accounts
            String checkSql = "SELECT COUNT(*) FROM accounts WHERE username = ? "
                    + "UNION ALL "
                    + "SELECT COUNT(*) FROM pending_accounts WHERE username = ?";
            PreparedStatement checkPst = conn.prepareStatement(checkSql);
            checkPst.setString(1, username);
            checkPst.setString(2, username);

            ResultSet rs = checkPst.executeQuery();
            boolean exists = false;
            while (rs.next()) {
                if (rs.getInt(1) > 0) {
                    exists = true;
                    break;
                }
            }

            if (exists) {
                JOptionPane.showMessageDialog(this, "Username already exists in the system!");
                return;
            }

            // STEP 1: Generate new number using professor_id_gen auto_increment table
            String genSql = "INSERT INTO professor_id_gen VALUES (NULL)";
            PreparedStatement genPst = conn.prepareStatement(genSql, Statement.RETURN_GENERATED_KEYS);
            genPst.executeUpdate();

            ResultSet genRs = genPst.getGeneratedKeys();
            int newNumber = 0;
            if (genRs.next()) {
                newNumber = genRs.getInt(1);  // get the generated auto_increment number
            }
            genRs.close();
            genPst.close();

            // STEP 2: Build professor ID using the generated number
            String professorId = "PROF-" + String.format("%04d", newNumber);
            String password = professorId; // password same as ID

            // STEP 3: Insert into accounts table
            String insertSql = "INSERT INTO accounts (id, fullname, username, password, role) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertPst = conn.prepareStatement(insertSql);
            insertPst.setString(1, professorId);
            insertPst.setString(2, fullName);
            insertPst.setString(3, username);
            insertPst.setString(4, password);
            insertPst.setString(5, "professor");

            int rows = insertPst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Professor account created! ID: " + professorId);

                profUser.setText("");
                profName.setText("");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn52ActionPerformed

    private void btn53ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn53ActionPerformed
        // TODO add your handling code here:
        profUser.setText("");
        profName.setText("");
    }//GEN-LAST:event_btn53ActionPerformed

    private void btn54ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn54ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn54ActionPerformed

    private void regNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_regNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_regNameActionPerformed

    private void regUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_regUserActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_regUserActionPerformed

    private void btn55ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn55ActionPerformed
        // TODO add your handling code here:
        if (regName.getText().trim().isEmpty() || regUser.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        String username = regUser.getText().trim();
        String fullName = regName.getText().trim();

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String checkSql = "SELECT COUNT(*) FROM accounts WHERE username = ? " + "UNION ALL " + "SELECT COUNT(*) FROM pending_accounts WHERE username = ?";
            PreparedStatement checkPst = conn.prepareStatement(checkSql);
            checkPst.setString(1, username);
            checkPst.setString(2, username);

            ResultSet rs = checkPst.executeQuery();
            boolean exists = false;
            while (rs.next()) {
                if (rs.getInt(1) > 0) {
                    exists = true;
                    break;
                }
            }

            if (exists) {
                JOptionPane.showMessageDialog(this, "Username already exists in the system!");
                return;
            }

            String countQuery = "SELECT COUNT(*) FROM accounts WHERE role = 'registrar'";
            PreparedStatement countPst = conn.prepareStatement(countQuery);
            ResultSet countRs = countPst.executeQuery();

            int count = 0;
            if (countRs.next()) {
                count = countRs.getInt(1);
            }

            int newNumber = count + 1;
            String registrarID = "REG-" + String.format("%04d", newNumber);
            String password = registrarID;

            String insertSql = "INSERT INTO accounts (id, fullname, username, password, role) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertPst = conn.prepareStatement(insertSql);
            insertPst.setString(1, registrarID);
            insertPst.setString(2, fullName);
            insertPst.setString(3, username);
            insertPst.setString(4, password);
            insertPst.setString(5, "registrar");

            int rows = insertPst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Registrar account created! ID: " + registrarID);

                regUser.setText("");
                regName.setText("");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }//GEN-LAST:event_btn55ActionPerformed

    private void btn56ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn56ActionPerformed
        // TODO add your handling code here:
        regUser.setText("");
        regName.setText("");
    }//GEN-LAST:event_btn56ActionPerformed

    private void btn57ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn57ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn57ActionPerformed

    private void btn58ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn58ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "view accounts");
    }//GEN-LAST:event_btn58ActionPerformed

    private void btn59ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn59ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn59ActionPerformed

    private void btn61ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn61ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn61ActionPerformed

    private void btn62ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn62ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn62ActionPerformed

    private void btn63ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn63ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "view accounts");
    }//GEN-LAST:event_btn63ActionPerformed

    private void btn64ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn64ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn64ActionPerformed

    private void btn66ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn66ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn66ActionPerformed

    private void btn67ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn67ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "accounts");
    }//GEN-LAST:event_btn67ActionPerformed

    private void btn68ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn68ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "view accounts");
    }//GEN-LAST:event_btn68ActionPerformed

    private void btn69ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn69ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "view professor");
        loadProfessorAccounts();
    }//GEN-LAST:event_btn69ActionPerformed

    private void btn70ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn70ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "view registrar");
        loadRegistrarAccount();
    }//GEN-LAST:event_btn70ActionPerformed

    private void btn71ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn71ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn71ActionPerformed

    private void btn72ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn72ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn72ActionPerformed

    private void btn73ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn73ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn73ActionPerformed

    private void btn74ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn74ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn74ActionPerformed

    private void btn75ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn75ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn75ActionPerformed

    private void btn76ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn76ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn76ActionPerformed

    private void btn77ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn77ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn77ActionPerformed

    private void btn78ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn78ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn78ActionPerformed

    private void btn79ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn79ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn79ActionPerformed

    private void btn80ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn80ActionPerformed
       // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn80ActionPerformed

    private void btn82ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn82ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn82ActionPerformed

    private void btn83ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn83ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn83ActionPerformed

    
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AdminDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel accounts;
    private javax.swing.JButton btn;
    private javax.swing.JButton btn1;
    private javax.swing.JButton btn10;
    private javax.swing.JButton btn11;
    private javax.swing.JButton btn12;
    private javax.swing.JButton btn13;
    private javax.swing.JButton btn14;
    private javax.swing.JButton btn15;
    private javax.swing.JButton btn16;
    private javax.swing.JButton btn17;
    private javax.swing.JButton btn18;
    private javax.swing.JButton btn19;
    private javax.swing.JButton btn2;
    private javax.swing.JButton btn20;
    private javax.swing.JButton btn21;
    private javax.swing.JButton btn22;
    private javax.swing.JButton btn23;
    private javax.swing.JButton btn24;
    private javax.swing.JButton btn25;
    private javax.swing.JButton btn26;
    private javax.swing.JButton btn27;
    private javax.swing.JButton btn28;
    private javax.swing.JButton btn29;
    private javax.swing.JButton btn3;
    private javax.swing.JButton btn30;
    private javax.swing.JButton btn31;
    private javax.swing.JButton btn32;
    private javax.swing.JButton btn33;
    private javax.swing.JButton btn34;
    private javax.swing.JButton btn35;
    private javax.swing.JButton btn36;
    private javax.swing.JButton btn37;
    private javax.swing.JButton btn38;
    private javax.swing.JButton btn4;
    private javax.swing.JButton btn5;
    private javax.swing.JButton btn52;
    private javax.swing.JButton btn53;
    private javax.swing.JButton btn54;
    private javax.swing.JButton btn55;
    private javax.swing.JButton btn56;
    private javax.swing.JButton btn57;
    private javax.swing.JButton btn58;
    private javax.swing.JButton btn59;
    private javax.swing.JButton btn6;
    private javax.swing.JButton btn61;
    private javax.swing.JButton btn62;
    private javax.swing.JButton btn63;
    private javax.swing.JButton btn64;
    private javax.swing.JButton btn66;
    private javax.swing.JButton btn67;
    private javax.swing.JButton btn68;
    private javax.swing.JButton btn69;
    private javax.swing.JButton btn7;
    private javax.swing.JButton btn70;
    private javax.swing.JButton btn71;
    private javax.swing.JButton btn72;
    private javax.swing.JButton btn73;
    private javax.swing.JButton btn74;
    private javax.swing.JButton btn75;
    private javax.swing.JButton btn76;
    private javax.swing.JButton btn77;
    private javax.swing.JButton btn78;
    private javax.swing.JButton btn79;
    private javax.swing.JButton btn8;
    private javax.swing.JButton btn80;
    private javax.swing.JButton btn82;
    private javax.swing.JButton btn83;
    private javax.swing.JButton btn9;
    private javax.swing.JPanel changePass;
    private javax.swing.JPanel container;
    private javax.swing.JPanel createAccounts;
    private javax.swing.JPanel createProfessor;
    private javax.swing.JPanel createRegistrar;
    private javax.swing.JPasswordField currentPass;
    private javax.swing.JPanel dashboard;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private javax.swing.JLabel line;
    private javax.swing.JLabel line1;
    private javax.swing.JLabel line25;
    private javax.swing.JLabel line26;
    private javax.swing.JLabel line27;
    private javax.swing.JLabel line28;
    private javax.swing.JLabel line29;
    private javax.swing.JLabel line30;
    private javax.swing.JLabel line31;
    private javax.swing.JLabel line32;
    private javax.swing.JLabel line33;
    private javax.swing.JLabel line34;
    private javax.swing.JLabel line35;
    private javax.swing.JLabel line36;
    private javax.swing.JLabel line37;
    private javax.swing.JLabel line38;
    private javax.swing.JLabel line39;
    private javax.swing.JLabel line40;
    private javax.swing.JLabel line41;
    private javax.swing.JLabel line42;
    private javax.swing.JLabel line8;
    private javax.swing.JPasswordField newPass;
    private javax.swing.JPasswordField newPass1;
    private javax.swing.JPanel pendingAccounts;
    private javax.swing.JTextField profName;
    private javax.swing.JTextField profUser;
    private javax.swing.JTextField regName;
    private javax.swing.JTextField regUser;
    private javax.swing.JPanel settings;
    private javax.swing.JPanel viewAccounts;
    private javax.swing.JPanel viewProfessor;
    private javax.swing.JPanel viewRegistrar;
    private javax.swing.JPanel viewStudents;
    // End of variables declaration//GEN-END:variables
}

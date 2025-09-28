/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package scholarship.application;

import java.awt.CardLayout;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

/**
 *
 * @author skyeism
 */
public class RegistrarDashboard extends javax.swing.JFrame {
    
    private String registrarName;
    private String registrarId;

    /**
     * Creates new form ProfessorDashboard
     */
    public RegistrarDashboard(String registrarName, String registrarId) {
        initComponents();
        this.registrarId = registrarId;
        
        setShape(new RoundRectangle2D.Double(0, 0, 1250, 750, 77, 77));
        setLocationRelativeTo(null);
        
        JLabel[] names = {
            regName, regName1, regName2, regName3, regName4, regName5, regName6
        };

        JLabel[] studentId = {
            regId, regId1, regId2, regId3, regId4, regId5, regId6
        };

        for (int i = 0; i < names.length; i++) {
            names[i].setText(registrarId);
            studentId[i].setText(registrarName);
        }
        
        
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // ----------------------------------------------------------------------------------------
        
        jScrollPane1.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane1.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane1.setViewportBorder(null);
        jScrollPane1.getViewport().setOpaque(false);
        jScrollPane1.setBorder(BorderFactory.createEmptyBorder());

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
                    String studentId = jTable1.getValueAt(selectedRow, 0).toString();
                    String fullName = jTable1.getValueAt(selectedRow, 1).toString();
                    String programName = jTable1.getValueAt(selectedRow, 2).toString();

                    String gradeValue = getGradeFromDatabase(studentId);
                    if (gradeValue == null || gradeValue.trim().isEmpty()) {
                        gradeValue = "-";
                    }

                    String appliedTime = getApplicationTime(studentId, programName);
                    if (appliedTime == null || appliedTime.trim().isEmpty()) {
                        appliedTime = "-";
                    }

                    Applicant approveFrame = new Applicant();
                    approveFrame.name.setText(fullName);
                    approveFrame.grade.setText(gradeValue);
                    approveFrame.program.setText(programName);
                    approveFrame.time.setText(appliedTime);

                    approveFrame.studentId = studentId;
                    approveFrame.programName = programName;

                    approveFrame.setVisible(true);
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
                    String studentId = jTable2.getValueAt(selectedRow, 0).toString();
                    String fullName = jTable2.getValueAt(selectedRow, 1).toString();
                    String programName = jTable2.getValueAt(selectedRow, 2).toString();

                    ViewScholar view = new ViewScholar();
                    view.name.setText(fullName);
                    view.program.setText(programName);

                    view.studentId = studentId;
                    view.programName = programName;

                    view.setVisible(true);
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
    }
    
    public RegistrarDashboard() {
        
    }
    
    public void loadScholarsHistory() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT a.id, a.fullname, h.scholarship_program, h.status, h.terminated_at "
                    + "FROM scholars_history h "
                    + "JOIN accounts a ON h.account_id = a.id "
                    + "ORDER BY h.terminated_at ASC";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model
                    = (javax.swing.table.DefaultTableModel) jTable3.getModel();

            model.setRowCount(0);
            model.setColumnCount(4);
            model.setColumnIdentifiers(new Object[]{
                "Student ID", "Full Name", "Scholarship Program", "Status"
            });
            
            jTable3.getColumnModel().getColumn(0).setPreferredWidth(0);
            jTable3.getColumnModel().getColumn(1).setPreferredWidth(170);
            jTable3.getColumnModel().getColumn(2).setPreferredWidth(190);
            jTable3.getColumnModel().getColumn(3).setPreferredWidth(0);

            while (rs.next()) {
                String accountId = rs.getString("id");
                String fullName = rs.getString("fullname");
                String program = rs.getString("scholarship_program");
                String terminated = rs.getString("status");

                model.addRow(new Object[]{accountId, fullName, program, terminated});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    public void loadActiveApplications() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT a.id, a.fullname, s.scholarship_program, s.status "
                    + "FROM scholarship_applicants s "
                    + "JOIN accounts a ON s.account_id = a.id "
                    + "WHERE s.status = 'active' "
                    + "ORDER BY s.id ASC";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model
                    = (javax.swing.table.DefaultTableModel) jTable2.getModel();

            model.setRowCount(0);
            model.setColumnCount(4);

            jTable2.getColumnModel().getColumn(0).setPreferredWidth(0);
            jTable2.getColumnModel().getColumn(1).setPreferredWidth(170);
            jTable2.getColumnModel().getColumn(2).setPreferredWidth(190);
            jTable2.getColumnModel().getColumn(3).setPreferredWidth(0);

            while (rs.next()) {
                String id = rs.getString("id");
                String fullName = rs.getString("fullname");
                String program = rs.getString("scholarship_program");
                String status = rs.getString("status");

                model.addRow(new Object[]{id, fullName, program, status});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    
    
    public static String getApplicationTime(String studentId, String programName) {
        String time = null;
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/kipsima",
                    "skye",
                    "admin"
            );

            String sql = "SELECT created_at FROM scholarship_applicants WHERE account_id = ? AND scholarship_program = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentId);
            stmt.setString(2, programName);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                time = rs.getString("created_at");
            }

            rs.close();
            stmt.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return time;
    }
    
    public void loadApplications() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT a.id, a.fullname, s.scholarship_program, s.status "
                    + "FROM scholarship_applicants s "
                    + "JOIN accounts a ON s.account_id = a.id "
                    + "WHERE s.status <> 'active' " 
                    + "ORDER BY s.id ASC;";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model
                    = (javax.swing.table.DefaultTableModel) jTable1.getModel();

            model.setRowCount(0);
            
            jTable1.getColumnModel().getColumn(0).setPreferredWidth(0);
            jTable1.getColumnModel().getColumn(1).setPreferredWidth(170);
            jTable1.getColumnModel().getColumn(2).setPreferredWidth(190);
            jTable1.getColumnModel().getColumn(3).setPreferredWidth(0);

            while (rs.next()) {
                String id = rs.getString("id");
                String fullName = rs.getString("fullname");
                String program = rs.getString("scholarship_program");
                String status = rs.getString("status");

                model.addRow(new Object[]{id, fullName, program, status});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    public void loadStudentAccounts() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT id, fullname FROM accounts WHERE role = 'student' ORDER BY id ASC;";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) jTable1.getModel();

            model.setRowCount(0);
            model.setColumnCount(2);

            jTable1.getColumnModel().getColumn(0).setPreferredWidth(0);
            jTable1.getColumnModel().getColumn(1).setPreferredWidth(470);
            

            while (rs.next()) {
                String id = rs.getString("id");
                String fullName = rs.getString("fullname");

                model.addRow(new Object[]{id, fullName});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    private String getGradeFromDatabase(String studentId) {
        String grade = null;
        String sql = "SELECT grade FROM accounts WHERE id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin"); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId); 

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    grade = rs.getString("grade");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return grade;
    }
    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btn7 = new javax.swing.JButton();
        container = new javax.swing.JPanel();
        dashboard = new javax.swing.JPanel();
        btn20 = new javax.swing.JButton();
        btn53 = new javax.swing.JButton();
        btn80 = new javax.swing.JButton();
        regId = new javax.swing.JLabel();
        regName = new javax.swing.JLabel();
        line15 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        services = new javax.swing.JPanel();
        btn16 = new javax.swing.JButton();
        btn18 = new javax.swing.JButton();
        btn51 = new javax.swing.JButton();
        btn6 = new javax.swing.JButton();
        btn14 = new javax.swing.JButton();
        btn81 = new javax.swing.JButton();
        regId1 = new javax.swing.JLabel();
        regName1 = new javax.swing.JLabel();
        line16 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        applicants = new javax.swing.JPanel();
        btn19 = new javax.swing.JButton();
        btn52 = new javax.swing.JButton();
        btn62 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        btn82 = new javax.swing.JButton();
        regId2 = new javax.swing.JLabel();
        regName2 = new javax.swing.JLabel();
        line17 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        activeApplicants = new javax.swing.JPanel();
        btn21 = new javax.swing.JButton();
        btn54 = new javax.swing.JButton();
        btn63 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        btn85 = new javax.swing.JButton();
        regId3 = new javax.swing.JLabel();
        regName3 = new javax.swing.JLabel();
        line18 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        history = new javax.swing.JPanel();
        btn24 = new javax.swing.JButton();
        btn57 = new javax.swing.JButton();
        btn65 = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        btn86 = new javax.swing.JButton();
        regId4 = new javax.swing.JLabel();
        regName4 = new javax.swing.JLabel();
        line19 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        settings = new javax.swing.JPanel();
        btn22 = new javax.swing.JButton();
        btn55 = new javax.swing.JButton();
        btn8 = new javax.swing.JButton();
        btn83 = new javax.swing.JButton();
        regId5 = new javax.swing.JLabel();
        regName5 = new javax.swing.JLabel();
        line20 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        change = new javax.swing.JPanel();
        btn23 = new javax.swing.JButton();
        btn56 = new javax.swing.JButton();
        btn64 = new javax.swing.JButton();
        btn84 = new javax.swing.JButton();
        regId6 = new javax.swing.JLabel();
        regName6 = new javax.swing.JLabel();
        line21 = new javax.swing.JLabel();
        currentPass = new javax.swing.JPasswordField();
        newPass = new javax.swing.JPasswordField();
        newPass1 = new javax.swing.JPasswordField();
        btn36 = new javax.swing.JButton();
        btn37 = new javax.swing.JButton();
        btn35 = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();

        btn7.setBackground(new Color(0,0,0,0));
        btn7.setBorder(null);
        btn7.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn7ActionPerformed(evt);
            }
        });

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(1250, 750));
        setMinimumSize(new java.awt.Dimension(1250, 750));
        setUndecorated(true);

        container.setMaximumSize(new java.awt.Dimension(1250, 750));
        container.setMinimumSize(new java.awt.Dimension(1250, 750));
        container.setPreferredSize(new java.awt.Dimension(1250, 750));
        container.setLayout(new java.awt.CardLayout());

        dashboard.setLayout(null);

        btn20.setBackground(new Color(0,0,0,0));
        btn20.setBorder(null);
        btn20.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn20ActionPerformed(evt);
            }
        });
        dashboard.add(btn20);
        btn20.setBounds(60, 190, 270, 80);

        btn53.setBackground(new Color(0,0,0,0));
        btn53.setBorder(null);
        btn53.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn53.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn53ActionPerformed(evt);
            }
        });
        dashboard.add(btn53);
        btn53.setBounds(60, 290, 270, 80);

        btn80.setBackground(new Color(0,0,0,0));
        btn80.setBorder(null);
        btn80.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn80.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn80ActionPerformed(evt);
            }
        });
        dashboard.add(btn80);
        btn80.setBounds(1130, 40, 60, 60);

        regId.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regId.setForeground(new java.awt.Color(239, 142, 152));
        regId.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regId.setText("ID");
        dashboard.add(regId);
        regId.setBounds(80, 550, 210, 40);

        regName.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regName.setForeground(new java.awt.Color(239, 142, 152));
        regName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regName.setText("NAME");
        dashboard.add(regName);
        regName.setBounds(80, 587, 210, 40);

        line15.setFont(new java.awt.Font("Nirmala Text", 0, 48)); // NOI18N
        line15.setForeground(new java.awt.Color(239, 142, 152));
        line15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line15.setText("__________");
        dashboard.add(line15);
        line15.setBounds(80, 560, 210, 60);

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student view.png"))); // NOI18N
        jLabel1.setText("jLabel1");
        dashboard.add(jLabel1);
        jLabel1.setBounds(0, 0, 1250, 750);

        container.add(dashboard, "card2");

        services.setLayout(null);

        btn16.setBackground(new Color(0,0,0,0));
        btn16.setBorder(null);
        btn16.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn16ActionPerformed(evt);
            }
        });
        services.add(btn16);
        btn16.setBounds(410, 580, 740, 140);

        btn18.setBackground(new Color(0,0,0,0));
        btn18.setBorder(null);
        btn18.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn18ActionPerformed(evt);
            }
        });
        services.add(btn18);
        btn18.setBounds(60, 190, 270, 80);

        btn51.setBackground(new Color(0,0,0,0));
        btn51.setBorder(null);
        btn51.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn51.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn51ActionPerformed(evt);
            }
        });
        services.add(btn51);
        btn51.setBounds(60, 290, 270, 80);

        btn6.setBackground(new Color(0,0,0,0));
        btn6.setBorder(null);
        btn6.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn6ActionPerformed(evt);
            }
        });
        services.add(btn6);
        btn6.setBounds(410, 250, 740, 140);

        btn14.setBackground(new Color(0,0,0,0));
        btn14.setBorder(null);
        btn14.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn14ActionPerformed(evt);
            }
        });
        services.add(btn14);
        btn14.setBounds(410, 410, 740, 140);

        btn81.setBackground(new Color(0,0,0,0));
        btn81.setBorder(null);
        btn81.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn81.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn81ActionPerformed(evt);
            }
        });
        services.add(btn81);
        btn81.setBounds(1130, 40, 60, 60);

        regId1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regId1.setForeground(new java.awt.Color(239, 142, 152));
        regId1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regId1.setText("ID");
        services.add(regId1);
        regId1.setBounds(80, 550, 210, 40);

        regName1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regName1.setForeground(new java.awt.Color(239, 142, 152));
        regName1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regName1.setText("NAME");
        services.add(regName1);
        regName1.setBounds(80, 587, 210, 40);

        line16.setFont(new java.awt.Font("Nirmala Text", 0, 48)); // NOI18N
        line16.setForeground(new java.awt.Color(239, 142, 152));
        line16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line16.setText("__________");
        services.add(line16);
        line16.setBounds(80, 560, 210, 60);

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/reg services.png"))); // NOI18N
        jLabel2.setText("jLabel2");
        services.add(jLabel2);
        jLabel2.setBounds(0, 0, 1250, 750);

        container.add(services, "services");

        applicants.setLayout(null);

        btn19.setBackground(new Color(0,0,0,0));
        btn19.setBorder(null);
        btn19.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn19ActionPerformed(evt);
            }
        });
        applicants.add(btn19);
        btn19.setBounds(60, 190, 270, 80);

        btn52.setBackground(new Color(0,0,0,0));
        btn52.setBorder(null);
        btn52.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn52.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn52ActionPerformed(evt);
            }
        });
        applicants.add(btn52);
        btn52.setBounds(60, 290, 270, 80);

        btn62.setBackground(new Color(0,0,0,0));
        btn62.setBorder(null);
        btn62.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn62.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn62ActionPerformed(evt);
            }
        });
        applicants.add(btn62);
        btn62.setBounds(480, 190, 100, 20);

        jScrollPane1.setBackground(new Color(0,0,0,0));
        jScrollPane1.setBorder(null);
        jScrollPane1.setForeground(new java.awt.Color(189, 95, 108));
        jScrollPane1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane1.setOpaque(false);

        jTable1.setBackground(new java.awt.Color(255, 250, 251));
        jTable1.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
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

        applicants.add(jScrollPane1);
        jScrollPane1.setBounds(410, 300, 760, 400);

        btn82.setBackground(new Color(0,0,0,0));
        btn82.setBorder(null);
        btn82.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn82.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn82ActionPerformed(evt);
            }
        });
        applicants.add(btn82);
        btn82.setBounds(1130, 40, 60, 60);

        regId2.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regId2.setForeground(new java.awt.Color(239, 142, 152));
        regId2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regId2.setText("ID");
        applicants.add(regId2);
        regId2.setBounds(80, 550, 210, 40);

        regName2.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regName2.setForeground(new java.awt.Color(239, 142, 152));
        regName2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regName2.setText("NAME");
        applicants.add(regName2);
        regName2.setBounds(80, 587, 210, 40);

        line17.setFont(new java.awt.Font("Nirmala Text", 0, 48)); // NOI18N
        line17.setForeground(new java.awt.Color(239, 142, 152));
        line17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line17.setText("__________");
        applicants.add(line17);
        line17.setBounds(80, 560, 210, 60);

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/reg applicants.png"))); // NOI18N
        jLabel3.setText("jLabel3");
        applicants.add(jLabel3);
        jLabel3.setBounds(0, 0, 1250, 750);

        container.add(applicants, "view");

        activeApplicants.setLayout(null);

        btn21.setBackground(new Color(0,0,0,0));
        btn21.setBorder(null);
        btn21.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn21ActionPerformed(evt);
            }
        });
        activeApplicants.add(btn21);
        btn21.setBounds(60, 190, 270, 80);

        btn54.setBackground(new Color(0,0,0,0));
        btn54.setBorder(null);
        btn54.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn54.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn54ActionPerformed(evt);
            }
        });
        activeApplicants.add(btn54);
        btn54.setBounds(60, 290, 270, 80);

        btn63.setBackground(new Color(0,0,0,0));
        btn63.setBorder(null);
        btn63.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn63.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn63ActionPerformed(evt);
            }
        });
        activeApplicants.add(btn63);
        btn63.setBounds(480, 190, 100, 20);

        jScrollPane2.setBackground(new Color(0,0,0,0));
        jScrollPane2.setBorder(null);
        jScrollPane2.setForeground(new java.awt.Color(189, 95, 108));
        jScrollPane2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane2.setOpaque(false);

        jTable2.setBackground(new java.awt.Color(255, 250, 251));
        jTable2.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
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

        activeApplicants.add(jScrollPane2);
        jScrollPane2.setBounds(410, 300, 760, 400);

        btn85.setBackground(new Color(0,0,0,0));
        btn85.setBorder(null);
        btn85.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn85.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn85ActionPerformed(evt);
            }
        });
        activeApplicants.add(btn85);
        btn85.setBounds(1130, 40, 60, 60);

        regId3.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regId3.setForeground(new java.awt.Color(239, 142, 152));
        regId3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regId3.setText("ID");
        activeApplicants.add(regId3);
        regId3.setBounds(80, 550, 210, 40);

        regName3.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regName3.setForeground(new java.awt.Color(239, 142, 152));
        regName3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regName3.setText("NAME");
        activeApplicants.add(regName3);
        regName3.setBounds(80, 587, 210, 40);

        line18.setFont(new java.awt.Font("Nirmala Text", 0, 48)); // NOI18N
        line18.setForeground(new java.awt.Color(239, 142, 152));
        line18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line18.setText("__________");
        activeApplicants.add(line18);
        line18.setBounds(80, 560, 210, 60);

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/reg active.png"))); // NOI18N
        jLabel4.setText("jLabel3");
        activeApplicants.add(jLabel4);
        jLabel4.setBounds(0, 0, 1250, 750);

        container.add(activeApplicants, "active");

        history.setLayout(null);

        btn24.setBackground(new Color(0,0,0,0));
        btn24.setBorder(null);
        btn24.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn24ActionPerformed(evt);
            }
        });
        history.add(btn24);
        btn24.setBounds(60, 190, 270, 80);

        btn57.setBackground(new Color(0,0,0,0));
        btn57.setBorder(null);
        btn57.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn57.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn57ActionPerformed(evt);
            }
        });
        history.add(btn57);
        btn57.setBounds(60, 290, 270, 80);

        btn65.setBackground(new Color(0,0,0,0));
        btn65.setBorder(null);
        btn65.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn65.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn65ActionPerformed(evt);
            }
        });
        history.add(btn65);
        btn65.setBounds(480, 190, 100, 20);

        jScrollPane3.setBackground(new Color(0,0,0,0));
        jScrollPane3.setBorder(null);
        jScrollPane3.setForeground(new java.awt.Color(189, 95, 108));
        jScrollPane3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane3.setOpaque(false);

        jTable3.setBackground(new java.awt.Color(255, 250, 251));
        jTable3.setFont(new java.awt.Font("Poppins", 0, 16)); // NOI18N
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

        history.add(jScrollPane3);
        jScrollPane3.setBounds(410, 300, 760, 400);

        btn86.setBackground(new Color(0,0,0,0));
        btn86.setBorder(null);
        btn86.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn86.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn86ActionPerformed(evt);
            }
        });
        history.add(btn86);
        btn86.setBounds(1130, 40, 60, 60);

        regId4.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regId4.setForeground(new java.awt.Color(239, 142, 152));
        regId4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regId4.setText("ID");
        history.add(regId4);
        regId4.setBounds(80, 550, 210, 40);

        regName4.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regName4.setForeground(new java.awt.Color(239, 142, 152));
        regName4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regName4.setText("NAME");
        history.add(regName4);
        regName4.setBounds(80, 587, 210, 40);

        line19.setFont(new java.awt.Font("Nirmala Text", 0, 48)); // NOI18N
        line19.setForeground(new java.awt.Color(239, 142, 152));
        line19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line19.setText("__________");
        history.add(line19);
        line19.setBounds(80, 560, 210, 60);

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/reg history.png"))); // NOI18N
        jLabel7.setText("jLabel3");
        history.add(jLabel7);
        jLabel7.setBounds(0, 0, 1250, 750);

        container.add(history, "history");

        settings.setLayout(null);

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

        btn55.setBackground(new Color(0,0,0,0));
        btn55.setBorder(null);
        btn55.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn55.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn55ActionPerformed(evt);
            }
        });
        settings.add(btn55);
        btn55.setBounds(60, 290, 270, 80);

        btn8.setBackground(new Color(0,0,0,0));
        btn8.setBorder(null);
        btn8.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn8ActionPerformed(evt);
            }
        });
        settings.add(btn8);
        btn8.setBounds(410, 250, 740, 140);

        btn83.setBackground(new Color(0,0,0,0));
        btn83.setBorder(null);
        btn83.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn83.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn83ActionPerformed(evt);
            }
        });
        settings.add(btn83);
        btn83.setBounds(1130, 40, 60, 60);

        regId5.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regId5.setForeground(new java.awt.Color(239, 142, 152));
        regId5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regId5.setText("ID");
        settings.add(regId5);
        regId5.setBounds(80, 550, 210, 40);

        regName5.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regName5.setForeground(new java.awt.Color(239, 142, 152));
        regName5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regName5.setText("NAME");
        settings.add(regName5);
        regName5.setBounds(80, 587, 210, 40);

        line20.setFont(new java.awt.Font("Nirmala Text", 0, 48)); // NOI18N
        line20.setForeground(new java.awt.Color(239, 142, 152));
        line20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line20.setText("__________");
        settings.add(line20);
        line20.setBounds(80, 560, 210, 60);

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student settings.png"))); // NOI18N
        jLabel5.setText("jLabel5");
        settings.add(jLabel5);
        jLabel5.setBounds(0, 0, 1250, 750);

        container.add(settings, "settings");

        change.setLayout(null);

        btn23.setBackground(new Color(0,0,0,0));
        btn23.setBorder(null);
        btn23.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn23ActionPerformed(evt);
            }
        });
        change.add(btn23);
        btn23.setBounds(60, 190, 270, 80);

        btn56.setBackground(new Color(0,0,0,0));
        btn56.setBorder(null);
        btn56.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn56.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn56ActionPerformed(evt);
            }
        });
        change.add(btn56);
        btn56.setBounds(60, 290, 270, 80);

        btn64.setBackground(new Color(0,0,0,0));
        btn64.setBorder(null);
        btn64.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn64.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn64ActionPerformed(evt);
            }
        });
        change.add(btn64);
        btn64.setBounds(480, 190, 90, 20);

        btn84.setBackground(new Color(0,0,0,0));
        btn84.setBorder(null);
        btn84.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn84.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn84ActionPerformed(evt);
            }
        });
        change.add(btn84);
        btn84.setBounds(1130, 40, 60, 60);

        regId6.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regId6.setForeground(new java.awt.Color(239, 142, 152));
        regId6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regId6.setText("ID");
        change.add(regId6);
        regId6.setBounds(80, 550, 210, 40);

        regName6.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        regName6.setForeground(new java.awt.Color(239, 142, 152));
        regName6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        regName6.setText("NAME");
        change.add(regName6);
        regName6.setBounds(80, 587, 210, 40);

        line21.setFont(new java.awt.Font("Nirmala Text", 0, 48)); // NOI18N
        line21.setForeground(new java.awt.Color(239, 142, 152));
        line21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line21.setText("__________");
        change.add(line21);
        line21.setBounds(80, 560, 210, 60);

        currentPass.setBackground(new Color(0,0,0,0));
        currentPass.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        currentPass.setBorder(null);
        change.add(currentPass);
        currentPass.setBounds(450, 390, 410, 60);

        newPass.setBackground(new Color(0,0,0,0));
        newPass.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        newPass.setBorder(null);
        change.add(newPass);
        newPass.setBounds(450, 490, 410, 60);

        newPass1.setBackground(new Color(0,0,0,0));
        newPass1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        newPass1.setBorder(null);
        change.add(newPass1);
        newPass1.setBounds(450, 590, 410, 60);

        btn36.setBackground(new Color(0,0,0,0));
        btn36.setBorder(null);
        btn36.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn36.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn36ActionPerformed(evt);
            }
        });
        change.add(btn36);
        btn36.setBounds(920, 495, 190, 50);

        btn37.setBackground(new Color(0,0,0,0));
        btn37.setBorder(null);
        btn37.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn37.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn37ActionPerformed(evt);
            }
        });
        change.add(btn37);
        btn37.setBounds(920, 570, 190, 50);

        btn35.setBackground(new Color(0,0,0,0));
        btn35.setBorder(null);
        btn35.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn35.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn35ActionPerformed(evt);
            }
        });
        change.add(btn35);
        btn35.setBounds(920, 420, 190, 50);

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student change pass.png"))); // NOI18N
        jLabel6.setText("jLabel6");
        change.add(jLabel6);
        jLabel6.setBounds(0, 0, 1250, 750);

        container.add(change, "password");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(container, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(container, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn18ActionPerformed
        // keep empty
        
    }//GEN-LAST:event_btn18ActionPerformed

    private void btn51ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn51ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn51ActionPerformed

    private void btn20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn20ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn20ActionPerformed

    private void btn53ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn53ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn53ActionPerformed

    private void btn19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn19ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn19ActionPerformed

    private void btn52ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn52ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn52ActionPerformed

    private void btn22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn22ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn22ActionPerformed

    private void btn55ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn55ActionPerformed
        // keep empty
    }//GEN-LAST:event_btn55ActionPerformed

    private void btn23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn23ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn23ActionPerformed

    private void btn56ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn56ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn56ActionPerformed

    private void btn6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn6ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "view");
        loadApplications();
    }//GEN-LAST:event_btn6ActionPerformed

    private void btn14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn14ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "active");
        loadActiveApplications();
    }//GEN-LAST:event_btn14ActionPerformed

    private void btn62ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn62ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn62ActionPerformed

    private void btn7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn7ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "programs");
    }//GEN-LAST:event_btn7ActionPerformed

    private void btn8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn8ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "password");
    }//GEN-LAST:event_btn8ActionPerformed

    private void btn64ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn64ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn64ActionPerformed

    private void btn80ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn80ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn80ActionPerformed

    private void btn81ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn81ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn81ActionPerformed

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

    private void btn84ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn84ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn84ActionPerformed

    private void btn21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn21ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn21ActionPerformed

    private void btn54ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn54ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn54ActionPerformed

    private void btn63ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn63ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn63ActionPerformed

    private void btn85ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn85ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn85ActionPerformed

    private void btn24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn24ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn24ActionPerformed

    private void btn57ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn57ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn57ActionPerformed

    private void btn65ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn65ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn65ActionPerformed

    private void btn86ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn86ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn86ActionPerformed

    private void btn16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn16ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "history");
        loadScholarsHistory();
    }//GEN-LAST:event_btn16ActionPerformed

    private void btn36ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn36ActionPerformed
        // TODO add your handling code here:
        currentPass.setText(null);
        newPass.setText(null);
        newPass1.setText(null);
    }//GEN-LAST:event_btn36ActionPerformed

    private void btn37ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn37ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn37ActionPerformed

    private void btn35ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn35ActionPerformed
        String currentPassword = new String(currentPass.getPassword());
        String newPassword = new String(newPass.getPassword());
        String confirmNewPassword = new String(newPass1.getPassword());

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmNewPassword.isEmpty()) {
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

            String select = "SELECT password FROM accounts WHERE id = ?";
            PreparedStatement checkPassPst = conn.prepareStatement(select);
            checkPassPst.setString(1, registrarId);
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
                JOptionPane.showMessageDialog(this, "Account not found.", "Error", JOptionPane.ERROR_MESSAGE);
                currentPass.setText(null);
                newPass.setText(null);
                newPass1.setText(null);
                return;
            }

            String update = "UPDATE accounts SET password = ? WHERE username = ?";
            PreparedStatement updatePst = conn.prepareStatement(update);
            updatePst.setString(1, newPassword);
            updatePst.setString(2, registrarId);

            int rowsAffected = updatePst.executeUpdate();

            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Password has been changed successfully!");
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
            java.util.logging.Logger.getLogger(RegistrarDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RegistrarDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RegistrarDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RegistrarDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RegistrarDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel activeApplicants;
    private javax.swing.JPanel applicants;
    private javax.swing.JButton btn14;
    private javax.swing.JButton btn16;
    private javax.swing.JButton btn18;
    private javax.swing.JButton btn19;
    private javax.swing.JButton btn20;
    private javax.swing.JButton btn21;
    private javax.swing.JButton btn22;
    private javax.swing.JButton btn23;
    private javax.swing.JButton btn24;
    private javax.swing.JButton btn35;
    private javax.swing.JButton btn36;
    private javax.swing.JButton btn37;
    private javax.swing.JButton btn51;
    private javax.swing.JButton btn52;
    private javax.swing.JButton btn53;
    private javax.swing.JButton btn54;
    private javax.swing.JButton btn55;
    private javax.swing.JButton btn56;
    private javax.swing.JButton btn57;
    private javax.swing.JButton btn6;
    private javax.swing.JButton btn62;
    private javax.swing.JButton btn63;
    private javax.swing.JButton btn64;
    private javax.swing.JButton btn65;
    private javax.swing.JButton btn7;
    private javax.swing.JButton btn8;
    private javax.swing.JButton btn80;
    private javax.swing.JButton btn81;
    private javax.swing.JButton btn82;
    private javax.swing.JButton btn83;
    private javax.swing.JButton btn84;
    private javax.swing.JButton btn85;
    private javax.swing.JButton btn86;
    private javax.swing.JPanel change;
    private javax.swing.JPanel container;
    private javax.swing.JPasswordField currentPass;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel history;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JLabel line15;
    private javax.swing.JLabel line16;
    private javax.swing.JLabel line17;
    private javax.swing.JLabel line18;
    private javax.swing.JLabel line19;
    private javax.swing.JLabel line20;
    private javax.swing.JLabel line21;
    private javax.swing.JPasswordField newPass;
    private javax.swing.JPasswordField newPass1;
    private javax.swing.JLabel regId;
    private javax.swing.JLabel regId1;
    private javax.swing.JLabel regId2;
    private javax.swing.JLabel regId3;
    private javax.swing.JLabel regId4;
    private javax.swing.JLabel regId5;
    private javax.swing.JLabel regId6;
    private javax.swing.JLabel regName;
    private javax.swing.JLabel regName1;
    private javax.swing.JLabel regName2;
    private javax.swing.JLabel regName3;
    private javax.swing.JLabel regName4;
    private javax.swing.JLabel regName5;
    private javax.swing.JLabel regName6;
    private javax.swing.JPanel services;
    private javax.swing.JPanel settings;
    // End of variables declaration//GEN-END:variables
}

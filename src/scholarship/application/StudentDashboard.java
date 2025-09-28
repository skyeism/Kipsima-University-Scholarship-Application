/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package scholarship.application;

import java.awt.CardLayout;
import java.awt.geom.RoundRectangle2D;
import java.awt.*;
import javax.swing.BorderFactory;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.*;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author skyeism
 */
public class StudentDashboard extends javax.swing.JFrame {
    
    
    private String studentID;
    private String studentName;

    /**
     * Creates new form StudentDashboard
     */
    public StudentDashboard(String studentID, String studentName) {
        initComponents();
        this.studentID = studentID;
        this.studentName = studentName;
        
        JLabel[] names = {
            studName, studName1, studName2, studName3, studName10, studName11, 
            studName12, studName13, studName14, studName15, studName16, studName17
        };
        
        JLabel[] studentId = {
            studId, studId1, studId2, studId3, studId10, studId11,
            studId12, studId13, studId14, studId15, studId16, studId17
        };
        
        for(int i = 0 ; i < names.length ; i++) {
            names[i].setText(studentID);
            studentId[i].setText(studentName);
        }
        
        
        
        
        
        loadStudentGrades(studentID);
        
        setShape(new RoundRectangle2D.Double(0, 0, 1250, 750, 77, 77));
        setLocationRelativeTo(null);
        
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
        
        // ----------------------------------------------------------------------------------------
        jScrollPane3.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane3.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        jScrollPane3.setViewportBorder(null);
        jScrollPane3.getViewport().setOpaque(false);
        jScrollPane3.setBorder(BorderFactory.createEmptyBorder());

        jTable2.setFocusable(false);
        jTable2.setRowSelectionAllowed(true);
        jTable2.setColumnSelectionAllowed(false);
        jTable2.setCellSelectionEnabled(false);
        
        
    }
    
    public StudentDashboard() {
        initComponents();

    }
    
    private String getStudentGrade(String studentId) {
        String grade = "-"; 
        String sql = "SELECT grade FROM accounts WHERE id = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {
            
            PreparedStatement ps = conn.prepareStatement(sql);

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
    
    public void loadScholarshipApplications(String studentID) {
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT scholarship_program, created_at AS applied_at, status "
                    + "FROM scholarship_applicants "
                    + "WHERE account_id = ? "
                    + "UNION ALL "
                    + "SELECT scholarship_program, terminated_at AS applied_at, status "
                    + "FROM scholars_history "
                    + "WHERE account_id = ? "
                    + "ORDER BY "
                    + "  CASE status "
                    + "    WHEN 'pending' THEN 1 "
                    + "    WHEN 'approved' THEN 2 "
                    + "    WHEN 'active' THEN 3 "
                    + "    WHEN 'declined' THEN 4 "
                    + "    WHEN 'terminated' THEN 5 "
                    + "    ELSE 6 "
                    + "  END ASC, applied_at DESC";
            

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, studentID);
            pst.setString(2, studentID);
            
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model
                    = (javax.swing.table.DefaultTableModel) jTable1.getModel();

            model.setRowCount(0);
            model.setColumnCount(3);

            model.setColumnIdentifiers(new Object[]{
                "Scholarship Program", "Date Applied", "Status"
            });

            jTable1.getColumnModel().getColumn(0).setPreferredWidth(300);
            jTable1.getColumnModel().getColumn(1).setPreferredWidth(220);
            jTable1.getColumnModel().getColumn(2).setPreferredWidth(110);

            while (rs.next()) {
                String program = rs.getString("scholarship_program");
                String dateApplied = rs.getString("applied_at"); // ✅ added back
                String status = rs.getString("status");

                model.addRow(new Object[]{program, dateApplied, status});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    public void loadStudentGrades(String studentID) {
        String[] columns = {"Subject", "Grade"};


        Object[][] rows = {
            {"Subject 1", "-"},
            {"Subject 2", "-"},
            {"Subject 3", "-"},
            {"Subject 4", "-"},
            {"Subject 5", "-"},
            {"GWA", "-"}
        };


        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
        };

        jTable2.setModel(model);

        double total = 0.0;
        int numericCount = 0;
   
        String sql = "SELECT s.subject_name, g.grade "
                + "FROM grades g "
                + "JOIN subjects s ON g.subject_id = s.subject_id "
                + "JOIN ( "
                + "   SELECT subject_id, MAX(created_at) AS latest_date "
                + "   FROM grades "
                + "   WHERE student_id = ? "
                + "   GROUP BY subject_id "
                + ") latest "
                + "   ON g.subject_id = latest.subject_id "
                + "   AND g.created_at = latest.latest_date "
                + "WHERE g.student_id = ? "
                + "ORDER BY s.subject_id ASC";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin"); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, studentID);
            pst.setString(2, studentID);
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String subjectName = rs.getString("subject_name");
                    String gradeStr = rs.getString("grade");

                    int rowIndex = -1;
                    if ("Subject 1".equalsIgnoreCase(subjectName)) {
                        rowIndex = 0;
                    } else if ("Subject 2".equalsIgnoreCase(subjectName)) {
                        rowIndex = 1;
                    } else if ("Subject 3".equalsIgnoreCase(subjectName)) {
                        rowIndex = 2;
                    } else if ("Subject 4".equalsIgnoreCase(subjectName)) {
                        rowIndex = 3;
                    } else if ("Subject 5".equalsIgnoreCase(subjectName)) {
                        rowIndex = 4;
                    }

                    if (rowIndex != -1) {
                        String display = (gradeStr == null || gradeStr.trim().isEmpty()) ? "-" : gradeStr;
                        model.setValueAt(display, rowIndex, 1);

                        if (display != null && !display.equals("-")) {
                            try {
                                double g = Double.parseDouble(display);
                                total += g;
                                numericCount++;
                            } catch (NumberFormatException nfe) {
                            }
                        }
                    }
                }
            }


            if (numericCount > 0) {
                double gwa = total / numericCount;
                model.setValueAt(String.format("%.2f", gwa), 5, 1);
            } else {
                model.setValueAt("-", 5, 1);
            }

            if (jTable2.getColumnCount() >= 2) {
                try {
                    jTable2.getColumnModel().getColumn(0).setPreferredWidth(700);
                    jTable2.getColumnModel().getColumn(1).setPreferredWidth(150);
                } catch (Exception ignore) {
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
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
        btn = new javax.swing.JButton();
        btn42 = new javax.swing.JButton();
        btn80 = new javax.swing.JButton();
        studId = new javax.swing.JLabel();
        studName = new javax.swing.JLabel();
        line = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        services = new javax.swing.JPanel();
        btn1 = new javax.swing.JButton();
        btn43 = new javax.swing.JButton();
        btn8 = new javax.swing.JButton();
        btn15 = new javax.swing.JButton();
        btn81 = new javax.swing.JButton();
        studId1 = new javax.swing.JLabel();
        studName1 = new javax.swing.JLabel();
        line1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        scholarshipServices = new javax.swing.JPanel();
        btn2 = new javax.swing.JButton();
        btn44 = new javax.swing.JButton();
        btn62 = new javax.swing.JButton();
        btn6 = new javax.swing.JButton();
        btn14 = new javax.swing.JButton();
        btn7 = new javax.swing.JButton();
        btn82 = new javax.swing.JButton();
        studId2 = new javax.swing.JLabel();
        studName2 = new javax.swing.JLabel();
        line2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        scholarshipPrograms = new javax.swing.JPanel();
        btn66 = new javax.swing.JButton();
        btn9 = new javax.swing.JButton();
        btn47 = new javax.swing.JButton();
        btn64 = new javax.swing.JButton();
        btn19 = new javax.swing.JButton();
        btn20 = new javax.swing.JButton();
        btn21 = new javax.swing.JButton();
        btn83 = new javax.swing.JButton();
        studId3 = new javax.swing.JLabel();
        studName3 = new javax.swing.JLabel();
        line3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        scholarship1 = new javax.swing.JPanel();
        btn71 = new javax.swing.JButton();
        btn48 = new javax.swing.JButton();
        btn10 = new javax.swing.JButton();
        btn65 = new javax.swing.JButton();
        btn67 = new javax.swing.JButton();
        btn85 = new javax.swing.JButton();
        studId10 = new javax.swing.JLabel();
        studName10 = new javax.swing.JLabel();
        line10 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        scholarship2 = new javax.swing.JPanel();
        btn72 = new javax.swing.JButton();
        btn13 = new javax.swing.JButton();
        btn16 = new javax.swing.JButton();
        btn50 = new javax.swing.JButton();
        btn68 = new javax.swing.JButton();
        btn84 = new javax.swing.JButton();
        studId11 = new javax.swing.JLabel();
        studName11 = new javax.swing.JLabel();
        line11 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        scholarship3 = new javax.swing.JPanel();
        btn73 = new javax.swing.JButton();
        btn11 = new javax.swing.JButton();
        btn12 = new javax.swing.JButton();
        btn49 = new javax.swing.JButton();
        btn69 = new javax.swing.JButton();
        btn86 = new javax.swing.JButton();
        studId12 = new javax.swing.JLabel();
        studName12 = new javax.swing.JLabel();
        line12 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        scholarshipApply = new javax.swing.JPanel();
        somethin = new javax.swing.JButton();
        btn51 = new javax.swing.JButton();
        btn17 = new javax.swing.JButton();
        btn18 = new javax.swing.JButton();
        btn70 = new javax.swing.JButton();
        scholarshipCombo = new javax.swing.JComboBox<>();
        btn87 = new javax.swing.JButton();
        studId13 = new javax.swing.JLabel();
        studName13 = new javax.swing.JLabel();
        line13 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        scholarshipStatus = new javax.swing.JPanel();
        btn22 = new javax.swing.JButton();
        btn52 = new javax.swing.JButton();
        btn23 = new javax.swing.JButton();
        btn74 = new javax.swing.JButton();
        btn88 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        studId14 = new javax.swing.JLabel();
        studName14 = new javax.swing.JLabel();
        line14 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        grade = new javax.swing.JPanel();
        btn24 = new javax.swing.JButton();
        btn53 = new javax.swing.JButton();
        btn89 = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        studId15 = new javax.swing.JLabel();
        studName15 = new javax.swing.JLabel();
        line15 = new javax.swing.JLabel();
        btn25 = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        settings = new javax.swing.JPanel();
        btn3 = new javax.swing.JButton();
        btn45 = new javax.swing.JButton();
        btn5 = new javax.swing.JButton();
        btn90 = new javax.swing.JButton();
        studId16 = new javax.swing.JLabel();
        studName16 = new javax.swing.JLabel();
        line16 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        changePass = new javax.swing.JPanel();
        btn4 = new javax.swing.JButton();
        btn46 = new javax.swing.JButton();
        btn63 = new javax.swing.JButton();
        btn91 = new javax.swing.JButton();
        currentPass = new javax.swing.JPasswordField();
        newPass = new javax.swing.JPasswordField();
        newPass1 = new javax.swing.JPasswordField();
        studId17 = new javax.swing.JLabel();
        studName17 = new javax.swing.JLabel();
        line17 = new javax.swing.JLabel();
        btn35 = new javax.swing.JButton();
        btn36 = new javax.swing.JButton();
        btn37 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1250, 750));
        setUndecorated(true);
        setSize(new java.awt.Dimension(1250, 750));

        container.setLayout(new java.awt.CardLayout());

        dashboard.setLayout(null);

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

        btn42.setBackground(new Color(0,0,0,0));
        btn42.setBorder(null);
        btn42.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn42.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn42ActionPerformed(evt);
            }
        });
        dashboard.add(btn42);
        btn42.setBounds(60, 290, 270, 80);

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

        studId.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId.setForeground(new java.awt.Color(239, 142, 152));
        studId.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId.setText("ID");
        dashboard.add(studId);
        studId.setBounds(80, 550, 210, 40);

        studName.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName.setForeground(new java.awt.Color(239, 142, 152));
        studName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName.setText("NAME");
        dashboard.add(studName);
        studName.setBounds(80, 587, 210, 40);

        line.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line.setForeground(new java.awt.Color(239, 142, 152));
        line.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line.setText("__________");
        dashboard.add(line);
        line.setBounds(80, 560, 210, 60);

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student view.png"))); // NOI18N
        jLabel1.setText("jLabel1");
        dashboard.add(jLabel1);
        jLabel1.setBounds(0, 0, 1250, 750);

        container.add(dashboard, "card2");

        services.setLayout(null);

        btn1.setBackground(new Color(0,0,0,0));
        btn1.setBorder(null);
        btn1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn1ActionPerformed(evt);
            }
        });
        services.add(btn1);
        btn1.setBounds(60, 190, 270, 80);

        btn43.setBackground(new Color(0,0,0,0));
        btn43.setBorder(null);
        btn43.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn43.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn43ActionPerformed(evt);
            }
        });
        services.add(btn43);
        btn43.setBounds(60, 290, 270, 80);

        btn8.setBackground(new Color(0,0,0,0));
        btn8.setBorder(null);
        btn8.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn8ActionPerformed(evt);
            }
        });
        services.add(btn8);
        btn8.setBounds(410, 250, 740, 140);

        btn15.setBackground(new Color(0,0,0,0));
        btn15.setBorder(null);
        btn15.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn15ActionPerformed(evt);
            }
        });
        services.add(btn15);
        btn15.setBounds(410, 410, 740, 140);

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

        studId1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId1.setForeground(new java.awt.Color(239, 142, 152));
        studId1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId1.setText("ID");
        services.add(studId1);
        studId1.setBounds(80, 550, 210, 40);

        studName1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName1.setForeground(new java.awt.Color(239, 142, 152));
        studName1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName1.setText("NAME");
        services.add(studName1);
        studName1.setBounds(80, 587, 210, 40);

        line1.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line1.setForeground(new java.awt.Color(239, 142, 152));
        line1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line1.setText("__________");
        services.add(line1);
        line1.setBounds(80, 560, 210, 60);

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student services.png"))); // NOI18N
        jLabel2.setText("jLabel2");
        services.add(jLabel2);
        jLabel2.setBounds(0, 0, 1250, 750);

        container.add(services, "services");

        scholarshipServices.setLayout(null);

        btn2.setBackground(new Color(0,0,0,0));
        btn2.setBorder(null);
        btn2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn2ActionPerformed(evt);
            }
        });
        scholarshipServices.add(btn2);
        btn2.setBounds(60, 190, 270, 80);

        btn44.setBackground(new Color(0,0,0,0));
        btn44.setBorder(null);
        btn44.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn44.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn44ActionPerformed(evt);
            }
        });
        scholarshipServices.add(btn44);
        btn44.setBounds(60, 290, 270, 80);

        btn62.setBackground(new Color(0,0,0,0));
        btn62.setBorder(null);
        btn62.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn62.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn62ActionPerformed(evt);
            }
        });
        scholarshipServices.add(btn62);
        btn62.setBounds(480, 190, 100, 20);

        btn6.setBackground(new Color(0,0,0,0));
        btn6.setBorder(null);
        btn6.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn6ActionPerformed(evt);
            }
        });
        scholarshipServices.add(btn6);
        btn6.setBounds(410, 250, 740, 140);

        btn14.setBackground(new Color(0,0,0,0));
        btn14.setBorder(null);
        btn14.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn14ActionPerformed(evt);
            }
        });
        scholarshipServices.add(btn14);
        btn14.setBounds(410, 410, 740, 140);

        btn7.setBackground(new Color(0,0,0,0));
        btn7.setBorder(null);
        btn7.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn7ActionPerformed(evt);
            }
        });
        scholarshipServices.add(btn7);
        btn7.setBounds(410, 580, 740, 140);

        btn82.setBackground(new Color(0,0,0,0));
        btn82.setBorder(null);
        btn82.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn82.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn82ActionPerformed(evt);
            }
        });
        scholarshipServices.add(btn82);
        btn82.setBounds(1130, 40, 60, 60);

        studId2.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId2.setForeground(new java.awt.Color(239, 142, 152));
        studId2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId2.setText("ID");
        scholarshipServices.add(studId2);
        studId2.setBounds(80, 550, 210, 40);

        studName2.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName2.setForeground(new java.awt.Color(239, 142, 152));
        studName2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName2.setText("NAME");
        scholarshipServices.add(studName2);
        studName2.setBounds(80, 587, 210, 40);

        line2.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line2.setForeground(new java.awt.Color(239, 142, 152));
        line2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line2.setText("__________");
        scholarshipServices.add(line2);
        line2.setBounds(80, 560, 210, 60);

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student scholarship services.png"))); // NOI18N
        jLabel3.setText("jLabel3");
        scholarshipServices.add(jLabel3);
        jLabel3.setBounds(0, 0, 1250, 750);

        container.add(scholarshipServices, "scholarship services");

        scholarshipPrograms.setLayout(null);

        btn66.setBackground(new Color(0,0,0,0));
        btn66.setBorder(null);
        btn66.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn66.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn66ActionPerformed(evt);
            }
        });
        scholarshipPrograms.add(btn66);
        btn66.setBounds(600, 190, 220, 20);

        btn9.setBackground(new Color(0,0,0,0));
        btn9.setBorder(null);
        btn9.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn9ActionPerformed(evt);
            }
        });
        scholarshipPrograms.add(btn9);
        btn9.setBounds(60, 190, 270, 80);

        btn47.setBackground(new Color(0,0,0,0));
        btn47.setBorder(null);
        btn47.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn47.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn47ActionPerformed(evt);
            }
        });
        scholarshipPrograms.add(btn47);
        btn47.setBounds(60, 290, 270, 80);

        btn64.setBackground(new Color(0,0,0,0));
        btn64.setBorder(null);
        btn64.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn64.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn64ActionPerformed(evt);
            }
        });
        scholarshipPrograms.add(btn64);
        btn64.setBounds(480, 190, 100, 20);

        btn19.setBackground(new Color(0,0,0,0));
        btn19.setBorder(null);
        btn19.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn19ActionPerformed(evt);
            }
        });
        scholarshipPrograms.add(btn19);
        btn19.setBounds(410, 250, 740, 140);

        btn20.setBackground(new Color(0,0,0,0));
        btn20.setBorder(null);
        btn20.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn20ActionPerformed(evt);
            }
        });
        scholarshipPrograms.add(btn20);
        btn20.setBounds(410, 580, 740, 140);

        btn21.setBackground(new Color(0,0,0,0));
        btn21.setBorder(null);
        btn21.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn21ActionPerformed(evt);
            }
        });
        scholarshipPrograms.add(btn21);
        btn21.setBounds(410, 410, 740, 140);

        btn83.setBackground(new Color(0,0,0,0));
        btn83.setBorder(null);
        btn83.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn83.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn83ActionPerformed(evt);
            }
        });
        scholarshipPrograms.add(btn83);
        btn83.setBounds(1130, 40, 60, 60);

        studId3.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId3.setForeground(new java.awt.Color(239, 142, 152));
        studId3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId3.setText("ID");
        scholarshipPrograms.add(studId3);
        studId3.setBounds(80, 550, 210, 40);

        studName3.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName3.setForeground(new java.awt.Color(239, 142, 152));
        studName3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName3.setText("NAME");
        scholarshipPrograms.add(studName3);
        studName3.setBounds(80, 587, 210, 40);

        line3.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line3.setForeground(new java.awt.Color(239, 142, 152));
        line3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line3.setText("__________");
        scholarshipPrograms.add(line3);
        line3.setBounds(80, 560, 210, 60);

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student scholarship programs.png"))); // NOI18N
        jLabel6.setText("jLabel6");
        scholarshipPrograms.add(jLabel6);
        jLabel6.setBounds(0, 0, 1250, 750);

        container.add(scholarshipPrograms, "programs");

        scholarship1.setLayout(null);

        btn71.setBackground(new Color(0,0,0,0));
        btn71.setBorder(null);
        btn71.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn71.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn71ActionPerformed(evt);
            }
        });
        scholarship1.add(btn71);
        btn71.setBounds(850, 190, 250, 20);

        btn48.setBackground(new Color(0,0,0,0));
        btn48.setBorder(null);
        btn48.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn48.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn48ActionPerformed(evt);
            }
        });
        scholarship1.add(btn48);
        btn48.setBounds(60, 290, 270, 80);

        btn10.setBackground(new Color(0,0,0,0));
        btn10.setBorder(null);
        btn10.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn10ActionPerformed(evt);
            }
        });
        scholarship1.add(btn10);
        btn10.setBounds(60, 190, 270, 80);

        btn65.setBackground(new Color(0,0,0,0));
        btn65.setBorder(null);
        btn65.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn65.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn65ActionPerformed(evt);
            }
        });
        scholarship1.add(btn65);
        btn65.setBounds(480, 190, 100, 20);

        btn67.setBackground(new Color(0,0,0,0));
        btn67.setBorder(null);
        btn67.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn67.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn67ActionPerformed(evt);
            }
        });
        scholarship1.add(btn67);
        btn67.setBounds(600, 190, 220, 20);

        btn85.setBackground(new Color(0,0,0,0));
        btn85.setBorder(null);
        btn85.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn85.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn85ActionPerformed(evt);
            }
        });
        scholarship1.add(btn85);
        btn85.setBounds(1130, 40, 60, 60);

        studId10.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId10.setForeground(new java.awt.Color(239, 142, 152));
        studId10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId10.setText("ID");
        scholarship1.add(studId10);
        studId10.setBounds(80, 550, 210, 40);

        studName10.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName10.setForeground(new java.awt.Color(239, 142, 152));
        studName10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName10.setText("NAME");
        scholarship1.add(studName10);
        studName10.setBounds(80, 587, 210, 40);

        line10.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line10.setForeground(new java.awt.Color(239, 142, 152));
        line10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line10.setText("__________");
        scholarship1.add(line10);
        line10.setBounds(80, 560, 210, 60);

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student scholarship 1.png"))); // NOI18N
        jLabel7.setText("jLabel7");
        scholarship1.add(jLabel7);
        jLabel7.setBounds(0, 0, 1250, 750);

        container.add(scholarship1, "1");

        scholarship2.setLayout(null);

        btn72.setBackground(new Color(0,0,0,0));
        btn72.setBorder(null);
        btn72.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn72.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn72ActionPerformed(evt);
            }
        });
        scholarship2.add(btn72);
        btn72.setBounds(850, 190, 250, 20);

        btn13.setBackground(new Color(0,0,0,0));
        btn13.setBorder(null);
        btn13.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn13ActionPerformed(evt);
            }
        });
        scholarship2.add(btn13);
        btn13.setBounds(470, 190, 100, 20);

        btn16.setBackground(new Color(0,0,0,0));
        btn16.setBorder(null);
        btn16.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn16ActionPerformed(evt);
            }
        });
        scholarship2.add(btn16);
        btn16.setBounds(60, 190, 270, 80);

        btn50.setBackground(new Color(0,0,0,0));
        btn50.setBorder(null);
        btn50.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn50.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn50ActionPerformed(evt);
            }
        });
        scholarship2.add(btn50);
        btn50.setBounds(60, 290, 270, 80);

        btn68.setBackground(new Color(0,0,0,0));
        btn68.setBorder(null);
        btn68.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn68.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn68ActionPerformed(evt);
            }
        });
        scholarship2.add(btn68);
        btn68.setBounds(600, 190, 220, 20);

        btn84.setBackground(new Color(0,0,0,0));
        btn84.setBorder(null);
        btn84.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn84.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn84ActionPerformed(evt);
            }
        });
        scholarship2.add(btn84);
        btn84.setBounds(1130, 40, 60, 60);

        studId11.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId11.setForeground(new java.awt.Color(239, 142, 152));
        studId11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId11.setText("ID");
        scholarship2.add(studId11);
        studId11.setBounds(80, 550, 210, 40);

        studName11.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName11.setForeground(new java.awt.Color(239, 142, 152));
        studName11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName11.setText("NAME");
        scholarship2.add(studName11);
        studName11.setBounds(80, 587, 210, 40);

        line11.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line11.setForeground(new java.awt.Color(239, 142, 152));
        line11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line11.setText("__________");
        scholarship2.add(line11);
        line11.setBounds(80, 560, 210, 60);

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student scholarship 2.png"))); // NOI18N
        jLabel8.setText("jLabel8");
        scholarship2.add(jLabel8);
        jLabel8.setBounds(0, 0, 1250, 750);

        container.add(scholarship2, "2");

        scholarship3.setLayout(null);

        btn73.setBackground(new Color(0,0,0,0));
        btn73.setBorder(null);
        btn73.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn73.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn73ActionPerformed(evt);
            }
        });
        scholarship3.add(btn73);
        btn73.setBounds(850, 190, 250, 20);

        btn11.setBackground(new Color(0,0,0,0));
        btn11.setBorder(null);
        btn11.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn11ActionPerformed(evt);
            }
        });
        scholarship3.add(btn11);
        btn11.setBounds(470, 190, 100, 20);

        btn12.setBackground(new Color(0,0,0,0));
        btn12.setBorder(null);
        btn12.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn12ActionPerformed(evt);
            }
        });
        scholarship3.add(btn12);
        btn12.setBounds(60, 190, 270, 80);

        btn49.setBackground(new Color(0,0,0,0));
        btn49.setBorder(null);
        btn49.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn49.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn49ActionPerformed(evt);
            }
        });
        scholarship3.add(btn49);
        btn49.setBounds(60, 290, 270, 80);

        btn69.setBackground(new Color(0,0,0,0));
        btn69.setBorder(null);
        btn69.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn69.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn69ActionPerformed(evt);
            }
        });
        scholarship3.add(btn69);
        btn69.setBounds(600, 190, 220, 20);

        btn86.setBackground(new Color(0,0,0,0));
        btn86.setBorder(null);
        btn86.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn86.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn86ActionPerformed(evt);
            }
        });
        scholarship3.add(btn86);
        btn86.setBounds(1130, 40, 60, 60);

        studId12.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId12.setForeground(new java.awt.Color(239, 142, 152));
        studId12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId12.setText("ID");
        scholarship3.add(studId12);
        studId12.setBounds(80, 550, 210, 40);

        studName12.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName12.setForeground(new java.awt.Color(239, 142, 152));
        studName12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName12.setText("NAME");
        scholarship3.add(studName12);
        studName12.setBounds(80, 587, 210, 40);

        line12.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line12.setForeground(new java.awt.Color(239, 142, 152));
        line12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line12.setText("__________");
        scholarship3.add(line12);
        line12.setBounds(80, 560, 210, 60);

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student scholarship 3.png"))); // NOI18N
        jLabel9.setText("jLabel8");
        scholarship3.add(jLabel9);
        jLabel9.setBounds(0, 0, 1250, 750);

        container.add(scholarship3, "3");

        scholarshipApply.setLayout(null);

        somethin.setBackground(new Color(0,0,0,0));
        somethin.setBorder(null);
        somethin.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        somethin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                somethinActionPerformed(evt);
            }
        });
        scholarshipApply.add(somethin);
        somethin.setBounds(920, 390, 180, 50);

        btn51.setBackground(new Color(0,0,0,0));
        btn51.setBorder(null);
        btn51.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn51.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn51ActionPerformed(evt);
            }
        });
        scholarshipApply.add(btn51);
        btn51.setBounds(60, 290, 270, 80);

        btn17.setBackground(new Color(0,0,0,0));
        btn17.setBorder(null);
        btn17.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn17ActionPerformed(evt);
            }
        });
        scholarshipApply.add(btn17);
        btn17.setBounds(480, 190, 100, 20);

        btn18.setBackground(new Color(0,0,0,0));
        btn18.setBorder(null);
        btn18.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn18ActionPerformed(evt);
            }
        });
        scholarshipApply.add(btn18);
        btn18.setBounds(60, 190, 270, 80);

        btn70.setBackground(new Color(0,0,0,0));
        btn70.setBorder(null);
        btn70.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn70.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn70ActionPerformed(evt);
            }
        });
        scholarshipApply.add(btn70);
        btn70.setBounds(600, 190, 220, 20);

        scholarshipCombo.setBackground(new Color(0,0,0,0));
        scholarshipCombo.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        scholarshipCombo.setForeground(new java.awt.Color(251, 202, 208));
        scholarshipCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { " ", "Kipsima Presidential Scholarship", "Kipsima \"Student Assistant\" Scholarship", "Kipsima Academic Excellence Grant " }));
        scholarshipCombo.setSelectedItem("Name");
        scholarshipCombo.setBorder(null);
        scholarshipCombo.setFocusable(false);
        scholarshipCombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                scholarshipComboActionPerformed(evt);
            }
        });
        scholarshipApply.add(scholarshipCombo);
        scholarshipCombo.setBounds(450, 404, 420, 30);

        btn87.setBackground(new Color(0,0,0,0));
        btn87.setBorder(null);
        btn87.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn87.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn87ActionPerformed(evt);
            }
        });
        scholarshipApply.add(btn87);
        btn87.setBounds(1130, 40, 60, 60);

        studId13.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId13.setForeground(new java.awt.Color(239, 142, 152));
        studId13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId13.setText("ID");
        scholarshipApply.add(studId13);
        studId13.setBounds(80, 550, 210, 40);

        studName13.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName13.setForeground(new java.awt.Color(239, 142, 152));
        studName13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName13.setText("NAME");
        scholarshipApply.add(studName13);
        studName13.setBounds(80, 587, 210, 40);

        line13.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line13.setForeground(new java.awt.Color(239, 142, 152));
        line13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line13.setText("__________");
        scholarshipApply.add(line13);
        line13.setBounds(80, 560, 210, 60);

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student apply scholarship.png"))); // NOI18N
        jLabel10.setText("jLabel8");
        scholarshipApply.add(jLabel10);
        jLabel10.setBounds(0, 0, 1250, 750);

        container.add(scholarshipApply, "apply");

        scholarshipStatus.setLayout(null);

        btn22.setBackground(new Color(0,0,0,0));
        btn22.setBorder(null);
        btn22.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn22ActionPerformed(evt);
            }
        });
        scholarshipStatus.add(btn22);
        btn22.setBounds(60, 190, 270, 80);

        btn52.setBackground(new Color(0,0,0,0));
        btn52.setBorder(null);
        btn52.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn52.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn52ActionPerformed(evt);
            }
        });
        scholarshipStatus.add(btn52);
        btn52.setBounds(60, 290, 270, 80);

        btn23.setBackground(new Color(0,0,0,0));
        btn23.setBorder(null);
        btn23.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn23ActionPerformed(evt);
            }
        });
        scholarshipStatus.add(btn23);
        btn23.setBounds(480, 190, 100, 20);

        btn74.setBackground(new Color(0,0,0,0));
        btn74.setBorder(null);
        btn74.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn74.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn74ActionPerformed(evt);
            }
        });
        scholarshipStatus.add(btn74);
        btn74.setBounds(600, 190, 220, 20);

        btn88.setBackground(new Color(0,0,0,0));
        btn88.setBorder(null);
        btn88.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn88.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn88ActionPerformed(evt);
            }
        });
        scholarshipStatus.add(btn88);
        btn88.setBounds(1130, 40, 60, 60);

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

        scholarshipStatus.add(jScrollPane1);
        jScrollPane1.setBounds(420, 300, 750, 400);

        studId14.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId14.setForeground(new java.awt.Color(239, 142, 152));
        studId14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId14.setText("ID");
        scholarshipStatus.add(studId14);
        studId14.setBounds(80, 550, 210, 40);

        studName14.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName14.setForeground(new java.awt.Color(239, 142, 152));
        studName14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName14.setText("NAME");
        scholarshipStatus.add(studName14);
        studName14.setBounds(80, 587, 210, 40);

        line14.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line14.setForeground(new java.awt.Color(239, 142, 152));
        line14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line14.setText("__________");
        scholarshipStatus.add(line14);
        line14.setBounds(80, 560, 210, 60);

        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student scholarship status.png"))); // NOI18N
        jLabel11.setText("jLabel11");
        scholarshipStatus.add(jLabel11);
        jLabel11.setBounds(0, 0, 1250, 750);

        container.add(scholarshipStatus, "status");

        grade.setLayout(null);

        btn24.setBackground(new Color(0,0,0,0));
        btn24.setBorder(null);
        btn24.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn24ActionPerformed(evt);
            }
        });
        grade.add(btn24);
        btn24.setBounds(60, 190, 270, 80);

        btn53.setBackground(new Color(0,0,0,0));
        btn53.setBorder(null);
        btn53.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn53.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn53ActionPerformed(evt);
            }
        });
        grade.add(btn53);
        btn53.setBounds(60, 290, 270, 80);

        btn89.setBackground(new Color(0,0,0,0));
        btn89.setBorder(null);
        btn89.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn89.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn89ActionPerformed(evt);
            }
        });
        grade.add(btn89);
        btn89.setBounds(1130, 40, 60, 60);

        jScrollPane3.setBackground(new Color(0,0,0,0));
        jScrollPane3.setBorder(null);
        jScrollPane3.setForeground(new java.awt.Color(189, 95, 108));
        jScrollPane3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane3.setOpaque(false);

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
        jTable2.setOpaque(false);
        jTable2.setRowHeight(30);
        jTable2.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable2.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jTable2.setShowGrid(true);
        jTable2.setTableHeader(null);
        jScrollPane3.setViewportView(jTable2);

        grade.add(jScrollPane3);
        jScrollPane3.setBounds(420, 300, 750, 400);

        studId15.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId15.setForeground(new java.awt.Color(239, 142, 152));
        studId15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId15.setText("ID");
        grade.add(studId15);
        studId15.setBounds(80, 550, 210, 40);

        studName15.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName15.setForeground(new java.awt.Color(239, 142, 152));
        studName15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName15.setText("NAME");
        grade.add(studName15);
        studName15.setBounds(80, 587, 210, 40);

        line15.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line15.setForeground(new java.awt.Color(239, 142, 152));
        line15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line15.setText("__________");
        grade.add(line15);
        line15.setBounds(80, 560, 210, 60);

        btn25.setBackground(new Color(0,0,0,0));
        btn25.setBorder(null);
        btn25.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn25.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn25ActionPerformed(evt);
            }
        });
        grade.add(btn25);
        btn25.setBounds(480, 190, 100, 20);

        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student grade.png"))); // NOI18N
        jLabel12.setText("jLabel12");
        grade.add(jLabel12);
        jLabel12.setBounds(0, 0, 1250, 750);

        container.add(grade, "grade");

        settings.setLayout(null);

        btn3.setBackground(new Color(0,0,0,0));
        btn3.setBorder(null);
        btn3.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn3ActionPerformed(evt);
            }
        });
        settings.add(btn3);
        btn3.setBounds(60, 190, 270, 80);

        btn45.setBackground(new Color(0,0,0,0));
        btn45.setBorder(null);
        btn45.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn45.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn45ActionPerformed(evt);
            }
        });
        settings.add(btn45);
        btn45.setBounds(60, 290, 270, 80);

        btn5.setBackground(new Color(0,0,0,0));
        btn5.setBorder(null);
        btn5.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn5ActionPerformed(evt);
            }
        });
        settings.add(btn5);
        btn5.setBounds(410, 250, 740, 140);

        btn90.setBackground(new Color(0,0,0,0));
        btn90.setBorder(null);
        btn90.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn90.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn90ActionPerformed(evt);
            }
        });
        settings.add(btn90);
        btn90.setBounds(1130, 40, 60, 60);

        studId16.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId16.setForeground(new java.awt.Color(239, 142, 152));
        studId16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId16.setText("ID");
        settings.add(studId16);
        studId16.setBounds(80, 550, 210, 40);

        studName16.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName16.setForeground(new java.awt.Color(239, 142, 152));
        studName16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName16.setText("NAME");
        settings.add(studName16);
        studName16.setBounds(80, 587, 210, 40);

        line16.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line16.setForeground(new java.awt.Color(239, 142, 152));
        line16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line16.setText("__________");
        settings.add(line16);
        line16.setBounds(80, 560, 210, 60);

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student settings.png"))); // NOI18N
        jLabel4.setText("jLabel4");
        settings.add(jLabel4);
        jLabel4.setBounds(0, 0, 1250, 750);

        container.add(settings, "settings");

        changePass.setLayout(null);

        btn4.setBackground(new Color(0,0,0,0));
        btn4.setBorder(null);
        btn4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn4ActionPerformed(evt);
            }
        });
        changePass.add(btn4);
        btn4.setBounds(60, 190, 270, 80);

        btn46.setBackground(new Color(0,0,0,0));
        btn46.setBorder(null);
        btn46.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn46.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn46ActionPerformed(evt);
            }
        });
        changePass.add(btn46);
        btn46.setBounds(60, 290, 270, 80);

        btn63.setBackground(new Color(0,0,0,0));
        btn63.setBorder(null);
        btn63.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn63.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn63ActionPerformed(evt);
            }
        });
        changePass.add(btn63);
        btn63.setBounds(480, 190, 90, 20);

        btn91.setBackground(new Color(0,0,0,0));
        btn91.setBorder(null);
        btn91.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn91.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn91ActionPerformed(evt);
            }
        });
        changePass.add(btn91);
        btn91.setBounds(1130, 40, 60, 60);

        currentPass.setBackground(new Color(0,0,0,0));
        currentPass.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        currentPass.setBorder(null);
        changePass.add(currentPass);
        currentPass.setBounds(450, 390, 410, 60);

        newPass.setBackground(new Color(0,0,0,0));
        newPass.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        newPass.setBorder(null);
        changePass.add(newPass);
        newPass.setBounds(450, 490, 410, 60);

        newPass1.setBackground(new Color(0,0,0,0));
        newPass1.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        newPass1.setBorder(null);
        changePass.add(newPass1);
        newPass1.setBounds(450, 590, 410, 60);

        studId17.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studId17.setForeground(new java.awt.Color(239, 142, 152));
        studId17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studId17.setText("ID");
        changePass.add(studId17);
        studId17.setBounds(80, 550, 210, 40);

        studName17.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        studName17.setForeground(new java.awt.Color(239, 142, 152));
        studName17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        studName17.setText("NAME");
        changePass.add(studName17);
        studName17.setBounds(80, 587, 210, 40);

        line17.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line17.setForeground(new java.awt.Color(239, 142, 152));
        line17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line17.setText("__________");
        changePass.add(line17);
        line17.setBounds(80, 560, 210, 60);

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

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/student change pass.png"))); // NOI18N
        jLabel5.setText("jLabel5");
        changePass.add(jLabel5);
        jLabel5.setBounds(0, 0, 1250, 750);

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
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btnActionPerformed

    private void btn42ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn42ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn42ActionPerformed

    private void btn1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn1ActionPerformed
        // keep empty
        
    }//GEN-LAST:event_btn1ActionPerformed

    private void btn43ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn43ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn43ActionPerformed

    private void btn2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn2ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn2ActionPerformed

    private void btn44ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn44ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn44ActionPerformed

    private void btn62ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn62ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn62ActionPerformed

    private void btn3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn3ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn3ActionPerformed

    private void btn45ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn45ActionPerformed
        // keep empty
        
    }//GEN-LAST:event_btn45ActionPerformed

    private void btn4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn4ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn4ActionPerformed

    private void btn46ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn46ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn46ActionPerformed

    private void btn63ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn63ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn63ActionPerformed

    private void btn5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn5ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "change pass");
    }//GEN-LAST:event_btn5ActionPerformed

    private void btn6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn6ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "programs");
    }//GEN-LAST:event_btn6ActionPerformed

    private void btn14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn14ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "apply");
        scholarshipCombo.setSelectedIndex(0);
    }//GEN-LAST:event_btn14ActionPerformed

    private void btn7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn7ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "status");
        loadScholarshipApplications(studentID);
    }//GEN-LAST:event_btn7ActionPerformed

    private void btn8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn8ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "scholarship services");
    }//GEN-LAST:event_btn8ActionPerformed

    private void btn15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn15ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "grade");
        
        String grade =  getStudentGrade(studentID);
        loadStudentGrades(studentID);
    }//GEN-LAST:event_btn15ActionPerformed

    private void btn9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn9ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn9ActionPerformed

    private void btn47ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn47ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn47ActionPerformed

    private void btn64ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn64ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn64ActionPerformed

    private void btn48ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn48ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn48ActionPerformed

    private void btn10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn10ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn10ActionPerformed

    private void btn65ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn65ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn65ActionPerformed

    private void btn13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn13ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn13ActionPerformed

    private void btn16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn16ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn16ActionPerformed

    private void btn50ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn50ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn50ActionPerformed

    private void btn11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn11ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn11ActionPerformed

    private void btn12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn12ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn12ActionPerformed

    private void btn49ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn49ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn49ActionPerformed

    private void btn17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn17ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn17ActionPerformed

    private void btn18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn18ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn18ActionPerformed

    private void btn51ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn51ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn51ActionPerformed

    private void btn66ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn66ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "scholarship services");
    }//GEN-LAST:event_btn66ActionPerformed

    private void btn67ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn67ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "scholarship services");
    }//GEN-LAST:event_btn67ActionPerformed

    private void btn68ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn68ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "scholarship services");
    }//GEN-LAST:event_btn68ActionPerformed

    private void btn69ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn69ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "scholarship services");
    }//GEN-LAST:event_btn69ActionPerformed

    private void btn70ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn70ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "scholarship services");
    }//GEN-LAST:event_btn70ActionPerformed

    private void btn71ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn71ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "programs");
    }//GEN-LAST:event_btn71ActionPerformed

    private void btn72ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn72ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "programs");
    }//GEN-LAST:event_btn72ActionPerformed

    private void btn73ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn73ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "programs");
    }//GEN-LAST:event_btn73ActionPerformed

    private void btn19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn19ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "1");
    }//GEN-LAST:event_btn19ActionPerformed

    private void btn20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn20ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "2");
    }//GEN-LAST:event_btn20ActionPerformed

    private void btn21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn21ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "3");
    }//GEN-LAST:event_btn21ActionPerformed

    private void btn22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn22ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn22ActionPerformed

    private void btn52ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn52ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn52ActionPerformed

    private void btn23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn23ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn23ActionPerformed

    private void btn74ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn74ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "programs");
    }//GEN-LAST:event_btn74ActionPerformed

    private void btn24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn24ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn24ActionPerformed

    private void btn53ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn53ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn53ActionPerformed

    private void scholarshipComboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_scholarshipComboActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_scholarshipComboActionPerformed

    private void somethinActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_somethinActionPerformed
        // TODO add your handling code here:
        String selectedScholarship = (String) scholarshipCombo.getSelectedItem();

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {


            String getNameSql = "SELECT fullname FROM accounts WHERE id = ?";
            PreparedStatement namePst = conn.prepareStatement(getNameSql);
            namePst.setString(1, studentID);
            ResultSet nameRs = namePst.executeQuery();

            String studentName = "";
            if (nameRs.next()) {
                studentName = nameRs.getString("fullname");
            } else {
                JOptionPane.showMessageDialog(null, "Account not found. Please re-login.");
                return;
            }


            for (int i = 0; i < 5; i++) {
                Object val = jTable2.getValueAt(i, 1); 
                if (val == null || "-".equals(val.toString())) {
                    JOptionPane.showMessageDialog(null, "Some subjects are still not graded.");
                    return;
                }
            }


            double total = 0.0;
            int subjectCount = 5;  

            for (int i = 0; i < subjectCount; i++) {
                Object val = jTable2.getValueAt(i, 1);
                if (val != null && !"-".equals(val.toString())) {
                    total += Double.parseDouble(val.toString());
                }
            }

            double gwa = subjectCount > 0 ? total / subjectCount : 0.0;

            double requiredGwa = 0.0;
            boolean checkRequired = true;

            int selectedIndex = scholarshipCombo.getSelectedIndex(); 
            
            if (selectedIndex == 1) {
                requiredGwa = 3.75;
            } else if (selectedIndex == 2) {
                checkRequired = false;
            } else if (selectedIndex == 3) {
                requiredGwa = 3.5;
            } else {
                JOptionPane.showMessageDialog(null, "Please select a valid scholarship.");
                return;
            }

            if (checkRequired && gwa < requiredGwa) {
                JOptionPane.showMessageDialog(
                        null,
                        "Sorry, your GWA (" + gwa + ") does not meet the requirement (" + requiredGwa + ") for " + selectedScholarship
                );
                return;
            }

            String checkSql = "SELECT id FROM scholarship_applicants WHERE account_id = ? AND scholarship_program = ?";
            PreparedStatement checkPst = conn.prepareStatement(checkSql);
            checkPst.setString(1, studentID);
            checkPst.setString(2, selectedScholarship);
            ResultSet checkRs = checkPst.executeQuery();

            if (checkRs.next()) {
                JOptionPane.showMessageDialog(null, "You have already applied for this scholarship: " + selectedScholarship);
                return;
            }

            String activeSql = "SELECT id FROM scholarship_applicants WHERE account_id = ? AND status = 'active'";
            PreparedStatement activePst = conn.prepareStatement(activeSql);
            activePst.setString(1, studentID);
            ResultSet activeRs = activePst.executeQuery();

            if (activeRs.next()) {
                JOptionPane.showMessageDialog(null, "You already have an ACTIVE scholarship. You cannot apply for another one.");
                return;
            }

            String pendingSql = "SELECT id FROM scholarship_applicants WHERE account_id = ? AND status = 'pending'";
            PreparedStatement pendingPst = conn.prepareStatement(pendingSql);
            pendingPst.setString(1, studentID);
            ResultSet pendingRs = pendingPst.executeQuery();

            if (pendingRs.next()) {
                JOptionPane.showMessageDialog(null, "You have one remaining pending scholarship.");
                return;
            }

            String insertSql = "INSERT INTO scholarship_applicants (account_id, student_name, scholarship_program) VALUES (?, ?, ?)";
            PreparedStatement insertPst = conn.prepareStatement(insertSql);
            insertPst.setString(1, studentID);
            insertPst.setString(2, studentName);
            insertPst.setString(3, selectedScholarship);

            insertPst.executeUpdate();
            JOptionPane.showMessageDialog(null, "Application for " + selectedScholarship + " submitted successfully!");
            scholarshipCombo.setSelectedIndex(0);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }//GEN-LAST:event_somethinActionPerformed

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

    private void btn85ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn85ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn85ActionPerformed

    private void btn86ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn86ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn86ActionPerformed

    private void btn87ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn87ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn87ActionPerformed

    private void btn88ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn88ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn88ActionPerformed

    private void btn89ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn89ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn89ActionPerformed

    private void btn90ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn90ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn90ActionPerformed

    private void btn91ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn91ActionPerformed
        // TODO add your handling code here:
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            this.dispose();
            new Login().setVisible(true);
        }
    }//GEN-LAST:event_btn91ActionPerformed

    private void btn35ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn35ActionPerformed
        String currentPassword = new String(currentPass.getPassword());
        String newPassword = new String(newPass.getPassword());
        String confirmNewPassword = new String(newPass1.getPassword());

// Validation: empty fields
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmNewPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            currentPass.setText(null);
            newPass.setText(null);
            newPass1.setText(null);
            return;
        }

// Validation: password confirmation
        if (!newPassword.equals(confirmNewPassword)) {
            JOptionPane.showMessageDialog(this, "New password doesn't match.");
            currentPass.setText(null);
            newPass.setText(null);
            newPass1.setText(null);
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {


            // Step 1: Verify current password
            String select = "SELECT password FROM accounts WHERE id = ?";
            PreparedStatement checkPassPst = conn.prepareStatement(select);
            checkPassPst.setString(1, studentID);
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

            // Step 2: Update password
            String update = "UPDATE accounts SET password = ? WHERE id = ?";
            PreparedStatement updatePst = conn.prepareStatement(update);
            updatePst.setString(1, newPassword);
            updatePst.setString(2, studentID);
            
            System.out.println("Updating ID: " + studentID);
            System.out.println("New Password: " + newPassword);
            

            int rowsAffected = updatePst.executeUpdate();
            
            System.out.println("Rows affected: " + rowsAffected);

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

    private void btn36ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn36ActionPerformed
        // TODO add your handling code here:
        currentPass.setText(null);
        newPass.setText(null);
        newPass1.setText(null);
    }//GEN-LAST:event_btn36ActionPerformed

    private void btn37ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn37ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn37ActionPerformed

    private void btn25ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn25ActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_btn25ActionPerformed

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
            java.util.logging.Logger.getLogger(StudentDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(StudentDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(StudentDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(StudentDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new StudentDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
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
    private javax.swing.JButton btn3;
    private javax.swing.JButton btn35;
    private javax.swing.JButton btn36;
    private javax.swing.JButton btn37;
    private javax.swing.JButton btn4;
    private javax.swing.JButton btn42;
    private javax.swing.JButton btn43;
    private javax.swing.JButton btn44;
    private javax.swing.JButton btn45;
    private javax.swing.JButton btn46;
    private javax.swing.JButton btn47;
    private javax.swing.JButton btn48;
    private javax.swing.JButton btn49;
    private javax.swing.JButton btn5;
    private javax.swing.JButton btn50;
    private javax.swing.JButton btn51;
    private javax.swing.JButton btn52;
    private javax.swing.JButton btn53;
    private javax.swing.JButton btn6;
    private javax.swing.JButton btn62;
    private javax.swing.JButton btn63;
    private javax.swing.JButton btn64;
    private javax.swing.JButton btn65;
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
    private javax.swing.JButton btn8;
    private javax.swing.JButton btn80;
    private javax.swing.JButton btn81;
    private javax.swing.JButton btn82;
    private javax.swing.JButton btn83;
    private javax.swing.JButton btn84;
    private javax.swing.JButton btn85;
    private javax.swing.JButton btn86;
    private javax.swing.JButton btn87;
    private javax.swing.JButton btn88;
    private javax.swing.JButton btn89;
    private javax.swing.JButton btn9;
    private javax.swing.JButton btn90;
    private javax.swing.JButton btn91;
    private javax.swing.JPanel changePass;
    private javax.swing.JPanel container;
    private javax.swing.JPasswordField currentPass;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel grade;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JLabel line;
    private javax.swing.JLabel line1;
    private javax.swing.JLabel line10;
    private javax.swing.JLabel line11;
    private javax.swing.JLabel line12;
    private javax.swing.JLabel line13;
    private javax.swing.JLabel line14;
    private javax.swing.JLabel line15;
    private javax.swing.JLabel line16;
    private javax.swing.JLabel line17;
    private javax.swing.JLabel line2;
    private javax.swing.JLabel line3;
    private javax.swing.JPasswordField newPass;
    private javax.swing.JPasswordField newPass1;
    private javax.swing.JPanel scholarship1;
    private javax.swing.JPanel scholarship2;
    private javax.swing.JPanel scholarship3;
    private javax.swing.JPanel scholarshipApply;
    public static javax.swing.JComboBox<String> scholarshipCombo;
    private javax.swing.JPanel scholarshipPrograms;
    private javax.swing.JPanel scholarshipServices;
    private javax.swing.JPanel scholarshipStatus;
    private javax.swing.JPanel services;
    private javax.swing.JPanel settings;
    private javax.swing.JButton somethin;
    private javax.swing.JLabel studId;
    private javax.swing.JLabel studId1;
    private javax.swing.JLabel studId10;
    private javax.swing.JLabel studId11;
    private javax.swing.JLabel studId12;
    private javax.swing.JLabel studId13;
    private javax.swing.JLabel studId14;
    private javax.swing.JLabel studId15;
    private javax.swing.JLabel studId16;
    private javax.swing.JLabel studId17;
    private javax.swing.JLabel studId2;
    private javax.swing.JLabel studId3;
    private javax.swing.JLabel studName;
    private javax.swing.JLabel studName1;
    private javax.swing.JLabel studName10;
    private javax.swing.JLabel studName11;
    private javax.swing.JLabel studName12;
    private javax.swing.JLabel studName13;
    private javax.swing.JLabel studName14;
    private javax.swing.JLabel studName15;
    private javax.swing.JLabel studName16;
    private javax.swing.JLabel studName17;
    private javax.swing.JLabel studName2;
    private javax.swing.JLabel studName3;
    // End of variables declaration//GEN-END:variables
}

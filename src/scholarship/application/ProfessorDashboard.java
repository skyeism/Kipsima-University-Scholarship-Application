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
public class ProfessorDashboard extends javax.swing.JFrame {

    /**
     * Creates new form ProfessorDashboard
     */
    
    private String professorId;
    private int subjectId;
    private String professorName;
    

    public ProfessorDashboard(String professorId, String professorName) throws SQLException {
        initComponents();
        this.professorId = professorId;
        this.professorName = professorName;
        
        setShape(new RoundRectangle2D.Double(0, 0, 1250, 750, 77, 77));
        setLocationRelativeTo(null);
        
        JLabel[] names = {
            profName, profName1, profName2, profName3, profName4
        };

        JLabel[] studentId = {
            profId, profId1, profId2, profId3, profId4
        };

        for (int i = 0; i < names.length; i++) {
            names[i].setText(professorId);
            studentId[i].setText(professorName);
        }

        
        loadProfessorSubject(professorId);
       
        DefaultTableModel model = new DefaultTableModel(new String[]{"Subject ID", "Subject Name"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {
            String sql = "SELECT s.subject_id, s.subject_name "
                    + "FROM professor_subjects ps "
                    + "JOIN subjects s ON ps.subject_id = s.subject_id "
                    + "WHERE ps.professor_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, professorId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("subject_id"), rs.getString("subject_name")});
            }
        }
        
        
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

                    String grade = getGradeFromDatabase(studentId, subjectId);

                    if (grade == null || grade.trim().isEmpty()) {
                        grade = "-";
                    }

                    GradeStudent profile = new GradeStudent(studentId, fullName, grade, professorId, subjectId);
                    profile.setVisible(true);
                }
            }
        });

    }
    
    public ProfessorDashboard() {
        
    }
    
    private void loadProfessorSubject(String professorId) {
        String sql = "SELECT subject_id FROM professor_subjects "
                + "WHERE professor_id = ? AND active = 1 LIMIT 1";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/kipsima", "skye", "admin"); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, professorId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                subjectId = rs.getInt("subject_id");
                System.out.println("Active subject for prof " + professorId + ": " + subjectId);
            } else {
                subjectId = 0; // no subject assigned
                System.out.println("No active subject for prof " + professorId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
       
    public void loadStudentAccounts() {
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {

            String sql = "SELECT id, fullname FROM accounts WHERE role = 'student' ORDER BY id ASC";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            javax.swing.table.DefaultTableModel model
                    = (javax.swing.table.DefaultTableModel) jTable2.getModel();

            model.setRowCount(0);
            model.setColumnCount(2);

            jTable2.getColumnModel().getColumn(0).setPreferredWidth(0);
            jTable2.getColumnModel().getColumn(1).setPreferredWidth(470);

            while (rs.next()) {
                String id = rs.getString("id");
                String fullName = rs.getString("fullname");

                model.addRow(new Object[]{id, fullName});
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    
        private String getGradeFromDatabase(String studentId, int subjectId) {
        String grade = null;
        String sql = "SELECT grade FROM grades WHERE student_id = ? AND subject_id = ?";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/kipsima", "skye", "admin"); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setInt(2, subjectId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    grade = rs.getString("grade");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return grade != null ? grade : "-"; // return "-" if no grade found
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
        profId = new javax.swing.JLabel();
        profName = new javax.swing.JLabel();
        line = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        services = new javax.swing.JPanel();
        btn18 = new javax.swing.JButton();
        btn51 = new javax.swing.JButton();
        btn14 = new javax.swing.JButton();
        btn81 = new javax.swing.JButton();
        profId1 = new javax.swing.JLabel();
        profName1 = new javax.swing.JLabel();
        line1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        grade = new javax.swing.JPanel();
        btn21 = new javax.swing.JButton();
        btn54 = new javax.swing.JButton();
        btn63 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        btn82 = new javax.swing.JButton();
        profId2 = new javax.swing.JLabel();
        profName2 = new javax.swing.JLabel();
        line2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        settings = new javax.swing.JPanel();
        btn22 = new javax.swing.JButton();
        btn55 = new javax.swing.JButton();
        btn8 = new javax.swing.JButton();
        btn83 = new javax.swing.JButton();
        profId3 = new javax.swing.JLabel();
        profName3 = new javax.swing.JLabel();
        line3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        change = new javax.swing.JPanel();
        btn23 = new javax.swing.JButton();
        btn56 = new javax.swing.JButton();
        btn64 = new javax.swing.JButton();
        btn84 = new javax.swing.JButton();
        profId4 = new javax.swing.JLabel();
        profName4 = new javax.swing.JLabel();
        line4 = new javax.swing.JLabel();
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

        profId.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profId.setForeground(new java.awt.Color(239, 142, 152));
        profId.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profId.setText("ID");
        dashboard.add(profId);
        profId.setBounds(80, 550, 210, 40);

        profName.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profName.setForeground(new java.awt.Color(239, 142, 152));
        profName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profName.setText("NAME");
        dashboard.add(profName);
        profName.setBounds(80, 587, 210, 40);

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

        btn14.setBackground(new Color(0,0,0,0));
        btn14.setBorder(null);
        btn14.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn14ActionPerformed(evt);
            }
        });
        services.add(btn14);
        btn14.setBounds(410, 250, 740, 140);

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

        profId1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profId1.setForeground(new java.awt.Color(239, 142, 152));
        profId1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profId1.setText("ID");
        services.add(profId1);
        profId1.setBounds(80, 550, 210, 40);

        profName1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profName1.setForeground(new java.awt.Color(239, 142, 152));
        profName1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profName1.setText("NAME");
        services.add(profName1);
        profName1.setBounds(80, 587, 210, 40);

        line1.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line1.setForeground(new java.awt.Color(239, 142, 152));
        line1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line1.setText("__________");
        services.add(line1);
        line1.setBounds(80, 560, 210, 60);

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/prof services.png"))); // NOI18N
        jLabel2.setText("jLabel2");
        services.add(jLabel2);
        jLabel2.setBounds(0, 0, 1250, 750);

        container.add(services, "services");

        grade.setLayout(null);

        btn21.setBackground(new Color(0,0,0,0));
        btn21.setBorder(null);
        btn21.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn21ActionPerformed(evt);
            }
        });
        grade.add(btn21);
        btn21.setBounds(60, 190, 270, 80);

        btn54.setBackground(new Color(0,0,0,0));
        btn54.setBorder(null);
        btn54.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn54.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn54ActionPerformed(evt);
            }
        });
        grade.add(btn54);
        btn54.setBounds(60, 290, 270, 80);

        btn63.setBackground(new Color(0,0,0,0));
        btn63.setBorder(null);
        btn63.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn63.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn63ActionPerformed(evt);
            }
        });
        grade.add(btn63);
        btn63.setBounds(480, 190, 100, 20);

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

        grade.add(jScrollPane2);
        jScrollPane2.setBounds(420, 310, 750, 400);

        btn82.setBackground(new Color(0,0,0,0));
        btn82.setBorder(null);
        btn82.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btn82.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn82ActionPerformed(evt);
            }
        });
        grade.add(btn82);
        btn82.setBounds(1130, 40, 60, 60);

        profId2.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profId2.setForeground(new java.awt.Color(239, 142, 152));
        profId2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profId2.setText("ID");
        grade.add(profId2);
        profId2.setBounds(80, 550, 210, 40);

        profName2.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profName2.setForeground(new java.awt.Color(239, 142, 152));
        profName2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profName2.setText("NAME");
        grade.add(profName2);
        profName2.setBounds(80, 587, 210, 40);

        line2.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line2.setForeground(new java.awt.Color(239, 142, 152));
        line2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line2.setText("__________");
        grade.add(line2);
        line2.setBounds(80, 560, 210, 60);

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/prof grade students.png"))); // NOI18N
        jLabel4.setText("jLabel4");
        grade.add(jLabel4);
        jLabel4.setBounds(0, 0, 1250, 750);

        container.add(grade, "grade");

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

        profId3.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profId3.setForeground(new java.awt.Color(239, 142, 152));
        profId3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profId3.setText("ID");
        settings.add(profId3);
        profId3.setBounds(80, 550, 210, 40);

        profName3.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profName3.setForeground(new java.awt.Color(239, 142, 152));
        profName3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profName3.setText("NAME");
        settings.add(profName3);
        profName3.setBounds(80, 587, 210, 40);

        line3.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line3.setForeground(new java.awt.Color(239, 142, 152));
        line3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line3.setText("__________");
        settings.add(line3);
        line3.setBounds(80, 560, 210, 60);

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

        profId4.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profId4.setForeground(new java.awt.Color(239, 142, 152));
        profId4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profId4.setText("ID");
        change.add(profId4);
        profId4.setBounds(80, 550, 210, 40);

        profName4.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        profName4.setForeground(new java.awt.Color(239, 142, 152));
        profName4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        profName4.setText("NAME");
        change.add(profName4);
        profName4.setBounds(80, 587, 210, 40);

        line4.setFont(new java.awt.Font("Nirmala Text", 1, 48)); // NOI18N
        line4.setForeground(new java.awt.Color(239, 142, 152));
        line4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        line4.setText("__________");
        change.add(line4);
        line4.setBounds(80, 560, 210, 60);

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
            .addComponent(container, javax.swing.GroupLayout.DEFAULT_SIZE, 1250, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(container, javax.swing.GroupLayout.DEFAULT_SIZE, 750, Short.MAX_VALUE)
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

    private void btn21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn21ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn21ActionPerformed

    private void btn54ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn54ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "settings");
    }//GEN-LAST:event_btn54ActionPerformed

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

    private void btn14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn14ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "grade");
        loadStudentAccounts();
    }//GEN-LAST:event_btn14ActionPerformed

    private void btn63ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn63ActionPerformed
        // TODO add your handling code here:
        ((CardLayout) container.getLayout()).show(container, "services");
    }//GEN-LAST:event_btn63ActionPerformed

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
            checkPassPst.setString(1, professorId);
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
            String update = "UPDATE accounts SET password = ? WHERE username = ?";
            PreparedStatement updatePst = conn.prepareStatement(update);
            updatePst.setString(1, newPassword);
            updatePst.setString(2, professorId);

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
            java.util.logging.Logger.getLogger(ProfessorDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ProfessorDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ProfessorDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ProfessorDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ProfessorDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn14;
    private javax.swing.JButton btn18;
    private javax.swing.JButton btn20;
    private javax.swing.JButton btn21;
    private javax.swing.JButton btn22;
    private javax.swing.JButton btn23;
    private javax.swing.JButton btn35;
    private javax.swing.JButton btn36;
    private javax.swing.JButton btn37;
    private javax.swing.JButton btn51;
    private javax.swing.JButton btn53;
    private javax.swing.JButton btn54;
    private javax.swing.JButton btn55;
    private javax.swing.JButton btn56;
    private javax.swing.JButton btn63;
    private javax.swing.JButton btn64;
    private javax.swing.JButton btn7;
    private javax.swing.JButton btn8;
    private javax.swing.JButton btn80;
    private javax.swing.JButton btn81;
    private javax.swing.JButton btn82;
    private javax.swing.JButton btn83;
    private javax.swing.JButton btn84;
    private javax.swing.JPanel change;
    private javax.swing.JPanel container;
    private javax.swing.JPasswordField currentPass;
    private javax.swing.JPanel dashboard;
    private javax.swing.JPanel grade;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable2;
    private javax.swing.JLabel line;
    private javax.swing.JLabel line1;
    private javax.swing.JLabel line2;
    private javax.swing.JLabel line3;
    private javax.swing.JLabel line4;
    private javax.swing.JPasswordField newPass;
    private javax.swing.JPasswordField newPass1;
    private javax.swing.JLabel profId;
    private javax.swing.JLabel profId1;
    private javax.swing.JLabel profId2;
    private javax.swing.JLabel profId3;
    private javax.swing.JLabel profId4;
    private javax.swing.JLabel profName;
    private javax.swing.JLabel profName1;
    private javax.swing.JLabel profName2;
    private javax.swing.JLabel profName3;
    private javax.swing.JLabel profName4;
    private javax.swing.JPanel services;
    private javax.swing.JPanel settings;
    // End of variables declaration//GEN-END:variables
}

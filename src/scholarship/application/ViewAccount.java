/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package scholarship.application;

import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author skyeism
 */
public class ViewAccount extends javax.swing.JFrame {
    
    private AdminDashboard dashboard;
    private String role;
    private String professorId;
    private String lastSelectedSubject = null;

    /**
     * Creates new form ViewAccount
     */
    public ViewAccount(AdminDashboard dashboard, String role, String professorId) {
        this.dashboard = dashboard;
        this.role = role;
        initComponents();
        
        this.professorId = professorId;
        
        if (!"professor".equals(role)) jComboBox1.setVisible(false);
        
        if ("professor".equals(role)) loadProfessorSubject(professorId);
        
        setShape(new RoundRectangle2D.Double(0, 0, 800, 500, 32, 32));
        setLocationRelativeTo(null);
        
        jComboBox1.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    String newSubject = (String) jComboBox1.getSelectedItem();

                    if (lastSelectedSubject == null) {
                        lastSelectedSubject = newSubject;
                    }

                    int choice = JOptionPane.showConfirmDialog(
                            ViewAccount.this,
                            "Enroll this professor to " + newSubject + "?",
                            "Confirm Enrollment",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (choice == JOptionPane.YES_OPTION) {
                        try {
                            enrollProfessorToSubject(professorId, newSubject);
                            lastSelectedSubject = newSubject; 
                        } catch (SQLException ex) {
                            Logger.getLogger(ViewAccount.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    } else {
                        jComboBox1.setSelectedItem(lastSelectedSubject);
                    }
                }
            }
        });
        
    }
    
    
    
    public ViewAccount() {
        initComponents();
    }

    private void deletePendingAccount(String username) {
        String sql = "DELETE FROM accounts WHERE username = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin"); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(this, "Account deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "No matching record found to delete.");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
        private void loadProfessorSubject(String professorId) {
            String sql = "SELECT s.subject_name FROM professor_subjects ps "
                    + "JOIN subjects s ON ps.subject_id = s.subject_id "
                    + "WHERE ps.professor_id = ? AND ps.active = 1 LIMIT 1";
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin"); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, professorId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String subjectName = rs.getString("subject_name");
                        jComboBox1.setSelectedItem(subjectName);
                    } else {
                        jComboBox1.setSelectedItem("None"); // or index 0
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        private void enrollProfessorToSubject(String professorId, String subjectName) throws SQLException {
            String deactivateSql = "UPDATE professor_subjects SET active = 0 WHERE professor_id = ?";
            String insertSql
                    = "INSERT INTO professor_subjects (professor_id, subject_id, active) "
                    + "SELECT ?, subject_id, 1 FROM subjects WHERE subject_name = ? "
                    + "ON DUPLICATE KEY UPDATE active = 1, assigned_at = CURRENT_TIMESTAMP";

            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/kipsima", "skye", "admin")) {
                conn.setAutoCommit(false);
                try (PreparedStatement p1 = conn.prepareStatement(deactivateSql); PreparedStatement p2 = conn.prepareStatement(insertSql)) {

                    p1.setString(1, professorId);
                    p1.executeUpdate();

                    p2.setString(1, professorId);
                    p2.setString(2, subjectName);
                    int affected = p2.executeUpdate();
                    if (affected == 0) {
                        conn.rollback();
                        JOptionPane.showMessageDialog(null, "Subject not found: " + subjectName);
                        return;
                    }

                    conn.commit();
                    JOptionPane.showMessageDialog(null, "Professor assigned to " + subjectName);
                } catch (SQLException ex) {
                    conn.rollback();
                    throw ex;
                } finally {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error while enrolling professor: " + ex.getMessage());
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

        jPanel1 = new javax.swing.JPanel();
        name = new javax.swing.JLabel();
        username = new javax.swing.JLabel();
        jButton9 = new javax.swing.JButton();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton7 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        prof = new javax.swing.JLabel();
        student = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(800, 550));
        setUndecorated(true);

        jPanel1.setLayout(null);

        name.setFont(new java.awt.Font("Poppins", 0, 20)); // NOI18N
        name.setForeground(new java.awt.Color(231, 131, 141));
        name.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jPanel1.add(name);
        name.setBounds(305, 177, 390, 30);

        username.setFont(new java.awt.Font("Poppins", 0, 20)); // NOI18N
        username.setForeground(new java.awt.Color(231, 131, 141));
        username.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jPanel1.add(username);
        username.setBounds(305, 255, 390, 30);

        jButton9.setBackground(new Color(0,0,0,0));
        jButton9.setBorder(null);
        jButton9.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton9);
        jButton9.setBounds(80, 410, 180, 50);

        jComboBox1.setBackground(new Color(0,0,0,0));
        jComboBox1.setFont(new java.awt.Font("Poppins", 0, 18)); // NOI18N
        jComboBox1.setForeground(new java.awt.Color(251, 202, 208));
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "None", "Subject 1", "Subject 2", "Subject 3", "Subject 4", "Subject 5" }));
        jComboBox1.setSelectedItem("Name");
        jComboBox1.setBorder(null);
        jComboBox1.setFocusable(false);
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });
        jPanel1.add(jComboBox1);
        jComboBox1.setBounds(301, 333, 390, 30);

        jButton7.setBackground(new Color(0,0,0,0));
        jButton7.setBorder(null);
        jButton7.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton7);
        jButton7.setBounds(540, 410, 170, 50);

        jButton6.setBackground(new Color(0,0,0,0));
        jButton6.setBorder(null);
        jButton6.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton6);
        jButton6.setBounds(310, 410, 180, 50);

        jButton8.setBackground(new Color(0,0,0,0));
        jButton8.setBorder(null);
        jButton8.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton8);
        jButton8.setBounds(700, 20, 50, 50);

        prof.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it view prof.png"))); // NOI18N
        prof.setText("jLabel2");
        jPanel1.add(prof);
        prof.setBounds(0, 0, 800, 500);

        student.setIcon(new javax.swing.ImageIcon(getClass().getResource("/scholarship/application/it view student.png"))); // NOI18N
        student.setText("jLabel2");
        jPanel1.add(student);
        student.setBounds(0, 0, 800, 500);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 490, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
        String fullName = username.getText();
        String usernameValue = username.getText();

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete " + fullName + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            deletePendingAccount(usernameValue);
            dispose();
            
            if (role.equals("student")) {
                dashboard.loadStudentAccounts();
            } else if (role.equals("professor")) {
                dashboard.loadProfessorAccounts();
            } else if (role.equals("registrar")) {
                dashboard.loadRegistrarAccount();
            }

        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        String usernameValue = username.getText();

        if (usernameValue == null || usernameValue.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No username found to reset.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Reset password for " + usernameValue + " to their ID?",
                "Confirm Reset",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "UPDATE accounts SET password = id WHERE username = ?";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/kipsima", "skye", "admin"); PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, usernameValue);
            int rows = pst.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                        "Password reset successfully! It is now the same as the account ID.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "No account found with username: " + usernameValue);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error resetting password: " + ex.getMessage());
        }        // TODO add your handling code here:
 
    }//GEN-LAST:event_jButton9ActionPerformed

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
            java.util.logging.Logger.getLogger(ViewAccount.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ViewAccount.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ViewAccount.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ViewAccount.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ViewAccount().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    public static javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JPanel jPanel1;
    public javax.swing.JLabel name;
    public static javax.swing.JLabel prof;
    public static javax.swing.JLabel student;
    public javax.swing.JLabel username;
    // End of variables declaration//GEN-END:variables
}

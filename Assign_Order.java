/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package water_delivery_ordering_system;

import java.awt.Frame;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author sanoy
 */
public class Assign_Order extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Assign_Order.class.getName());
    // ✅ Load staff into JComboBox
    public Assign_Order() {
        initComponents();
        loadOrders();
        loadStaffList();
        setTitle("Water Delivery Ordering System");
        setLocationRelativeTo(null);
    }

    // === Load all Orders ===
    public void loadOrders() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_water_ordering", "root", "");
             Statement stmt = con.createStatement()){
                
             String sql = "SELECT * FROM order_table WHERE delivery_status IN ('Not Yet Delivered', 'Out for Delivery')";   
             ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("Order_ID"),
                    rs.getInt("Customer_ID"),
                    rs.getInt("Staff_ID"),
                    rs.getDate("Order_Date"),
                    rs.getString("Water_Type"),
                    rs.getInt("Quantity"),
                    rs.getDouble("Amount"),
                    rs.getString("Method"),
                    rs.getString("Delivery_Address"),
                    rs.getString("Delivery_Status"),
                    rs.getString("Payment_Status")
                };
                model.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage());
        }
    }

    // === Load staff in combo box ===
    private void loadStaffList() {
        cbStaffList.removeAllItems();
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_water_ordering", "root", "");
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT Staff_ID, CONCAT(First_Name, ' ', Last_Name) AS FullName FROM delivery_staff_table")) {

            while (rs.next()) {
                cbStaffList.addItem(rs.getInt("Staff_ID") + " - " + rs.getString("FullName"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading staff: " + e.getMessage());
        }
    }

    // === Archive Staff ===
    private void archiveStaff() {
        String staffIDStr = JOptionPane.showInputDialog(this, "Enter Staff ID to archive:");
        if (staffIDStr == null || staffIDStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Staff ID!");
            return;
        }

        int staffID = Integer.parseInt(staffIDStr);

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_water_ordering", "root", "")) {
            String insert = "INSERT INTO archived_staff_table (Staff_ID, First_Name, Middle_Name, Last_Name, Contact_No, Username, Password) "
                    + "SELECT Staff_ID, First_Name, Middle_Name, Last_Name, Contact_No, Username, Password "
                    + "FROM delivery_staff_table WHERE Staff_ID = ?";
            PreparedStatement pst = con.prepareStatement(insert);
            pst.setInt(1, staffID);
            int rows = pst.executeUpdate();

            if (rows > 0) {
                String delete = "DELETE FROM delivery_staff_table WHERE Staff_ID = ?";
                pst = con.prepareStatement(delete);
                pst.setInt(1, staffID);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Staff archived successfully!");

                // ✅ Remove staff from combo box immediately
                removeStaffFromComboBox(staffID);
            } else {
                JOptionPane.showMessageDialog(this, "No staff found with that ID.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error archiving staff: " + e.getMessage());
        }
    }

    // === Restore Staff ===
    private void restoreStaff() {
        String staffIDStr = JOptionPane.showInputDialog(this, "Enter Staff ID to restore:");
        if (staffIDStr == null || staffIDStr.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Staff ID!");
            return;
        }

        int staffID = Integer.parseInt(staffIDStr);

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_water_ordering", "root", "")) {
            String insert = "INSERT INTO delivery_staff_table (Staff_ID, First_Name, Middle_Name, Last_Name, Contact_No, Username, Password) "
                    + "SELECT Staff_ID, First_Name, Middle_Name, Last_Name, Contact_No, Username, Password "
                    + "FROM archived_staff_table WHERE Staff_ID = ?";
            PreparedStatement pst = con.prepareStatement(insert);
            pst.setInt(1, staffID);
            int rows = pst.executeUpdate();

            if (rows > 0) {
                String delete = "DELETE FROM archived_staff_table WHERE Staff_ID = ?";
                pst = con.prepareStatement(delete);
                pst.setInt(1, staffID);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Staff restored successfully!");

                // ✅ Add restored staff immediately to combo box
                addStaffToComboBox(staffID);
            } else {
                JOptionPane.showMessageDialog(this, "No archived staff found with that ID.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error restoring staff: " + e.getMessage());
        }
    }

    // ✅ Remove staff from combo box
    private void removeStaffFromComboBox(int staffID) {
        for (int i = 0; i < cbStaffList.getItemCount(); i++) {
            String item = cbStaffList.getItemAt(i);
            if (item.startsWith(staffID + " -")) {
                cbStaffList.removeItemAt(i);
                break;
            }
        }
    }

    // ✅ Add staff to combo box when restored
    private void addStaffToComboBox(int staffID) {
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_water_ordering", "root", "");
             PreparedStatement pst = con.prepareStatement(
                     "SELECT CONCAT(First_Name, ' ', Last_Name) AS FullName FROM delivery_staff_table WHERE Staff_ID = ?")) {
            pst.setInt(1, staffID);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                String fullName = rs.getString("FullName");
                cbStaffList.addItem(staffID + " - " + fullName);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding restored staff: " + e.getMessage());
        }
    }

    // === Refresh admin order table ===
    private void refreshAdminTable() {
        for (Frame frame : Frame.getFrames()) {
            if (frame instanceof Assign_Order) {
                ((Assign_Order) frame).loadOrders();
                break;
            }
        }
    }
    
  
    // Assign button click


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnAssign = new javax.swing.JButton();
        cbStaffList = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        btnArchiveStaff = new javax.swing.JButton();
        btnRestoreStaff = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton4 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        jPanel4.setBackground(new java.awt.Color(94, 185, 215));
        jPanel4.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 3, true));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Admin Dashboard");
        jPanel4.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 10, 320, 50));

        btnAssign.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAssign.setForeground(new java.awt.Color(0, 114, 153));
        btnAssign.setText("Assign");
        btnAssign.setBorder(null);
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });
        jPanel4.add(btnAssign, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 80, 110, 30));

        cbStaffList.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cbStaffList.setForeground(new java.awt.Color(0, 114, 153));
        cbStaffList.setBorder(null);
        cbStaffList.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbStaffListActionPerformed(evt);
            }
        });
        jPanel4.add(cbStaffList, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 80, -1, 30));

        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(0, 114, 153));
        jButton1.setText("Add Staff");
        jButton1.setAlignmentX(0.5F);
        jButton1.setBorder(null);
        jButton1.setMargin(new java.awt.Insets(5, 14, 5, 14));
        jButton1.setMaximumSize(new java.awt.Dimension(37, 37));
        jButton1.setMinimumSize(new java.awt.Dimension(37, 37));
        jButton1.setPreferredSize(new java.awt.Dimension(39, 39));
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 80, 140, 30));

        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(0, 114, 153));
        jButton2.setText("Log Out");
        jButton2.setBorder(null);
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 420, 90, 30));

        btnArchiveStaff.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnArchiveStaff.setForeground(new java.awt.Color(0, 114, 153));
        btnArchiveStaff.setText("Archive Staff");
        btnArchiveStaff.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnArchiveStaffActionPerformed(evt);
            }
        });
        jPanel4.add(btnArchiveStaff, new org.netbeans.lib.awtextra.AbsoluteConstraints(540, 420, 150, 30));

        btnRestoreStaff.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRestoreStaff.setForeground(new java.awt.Color(0, 114, 153));
        btnRestoreStaff.setText("Restore Staff");
        btnRestoreStaff.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRestoreStaffActionPerformed(evt);
            }
        });
        jPanel4.add(btnRestoreStaff, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 420, 150, 30));

        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton3.setForeground(new java.awt.Color(0, 114, 153));
        jButton3.setText("View Archive");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 420, 150, 30));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Order ID ", "Customer ID ", "Staff ID ", "Order Date", "Gallon Type", "Quantity", "Amount", "Method", "Delivery Address", "Delivery Status", "Payment Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.setMaximumSize(new java.awt.Dimension(2147483647, 100));
        jTable1.setRowHeight(50);
        jScrollPane1.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0) {
            jTable1.getColumnModel().getColumn(0).setResizable(false);
            jTable1.getColumnModel().getColumn(1).setResizable(false);
            jTable1.getColumnModel().getColumn(2).setResizable(false);
            jTable1.getColumnModel().getColumn(3).setResizable(false);
            jTable1.getColumnModel().getColumn(4).setResizable(false);
            jTable1.getColumnModel().getColumn(5).setResizable(false);
            jTable1.getColumnModel().getColumn(6).setResizable(false);
            jTable1.getColumnModel().getColumn(7).setResizable(false);
            jTable1.getColumnModel().getColumn(8).setResizable(false);
            jTable1.getColumnModel().getColumn(9).setResizable(false);
            jTable1.getColumnModel().getColumn(10).setResizable(false);
        }

        jPanel4.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 130, 960, 250));

        jButton4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton4.setForeground(new java.awt.Color(0, 114, 153));
        jButton4.setText("Order History");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel4.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 80, 130, 30));

        getContentPane().add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 960, 490));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        Login_Signup home = new Login_Signup();
        home.setVisible(true);   // show the home page
        this.dispose();           // close the Services
    }//GEN-LAST:event_jButton2ActionPerformed

    private void cbStaffListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbStaffListActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbStaffListActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        Delivery_Staff staff = new Delivery_Staff();
        staff.setVisible(true);   // show the home page
        this.dispose();           // close the About Us
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
        int selectedRow = jTable1.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order first!");
            return;
        }

        String selectedStaff = (String) cbStaffList.getSelectedItem();
        if (selectedStaff == null || selectedStaff.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please choose a delivery staff!");
            return;
        }

        int staffID = Integer.parseInt(selectedStaff.split(" - ")[0]);
        int orderID = Integer.parseInt(jTable1.getValueAt(selectedRow, 0).toString());
        String currentStatus = jTable1.getValueAt(selectedRow, 9).toString();

        if (currentStatus.equalsIgnoreCase("Delivered")) {
            JOptionPane.showMessageDialog(this, "This order has already been delivered!");
            return;
        }

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_water_ordering", "root", "")) {
            String query = "UPDATE order_table SET Staff_ID = ?, Delivery_Status = 'Out for Delivery' WHERE Order_ID = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, staffID);
            pst.setInt(2, orderID);
            int updated = pst.executeUpdate();

            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Staff assigned successfully!");
                loadOrders();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to assign staff.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error assigning staff: " + e.getMessage());
        }

    }//GEN-LAST:event_btnAssignActionPerformed

    private void btnArchiveStaffActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnArchiveStaffActionPerformed
        archiveStaff();
    }//GEN-LAST:event_btnArchiveStaffActionPerformed

    private void btnRestoreStaffActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRestoreStaffActionPerformed
        restoreStaff();
    }//GEN-LAST:event_btnRestoreStaffActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        View_Archived_Staff arc = new View_Archived_Staff();
        arc.setVisible(true);   
        this.dispose();           
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        OrderHistory dashboard = new OrderHistory();
            dashboard.setVisible(true);
            this.dispose();
    }//GEN-LAST:event_jButton4ActionPerformed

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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Assign_Order().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnArchiveStaff;
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnRestoreStaff;
    private javax.swing.JComboBox<String> cbStaffList;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}

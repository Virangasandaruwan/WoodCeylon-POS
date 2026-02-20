package lk.ijse.woodceylon.model;

import java.io.InputStream;
import lk.ijse.woodceylon.db.DBConnection;
import lk.ijse.woodceylon.dto.CustomerDTO;
import lk.ijse.woodceylon.dto.EmployeeDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class EmployeeModel {

    public String addEmployee(EmployeeDTO employeeDTO) throws Exception {

        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "INSERT INTO Employee (Employee_ID,Name,Phone,Email,Address) VALUES (?,?,?,?,?)";

        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, employeeDTO.getEmployee_ID());
        pstmt.setString(2, employeeDTO.getName());
        pstmt.setString(3, employeeDTO.getPhone());
        pstmt.setString(4, employeeDTO.getEmail());
        pstmt.setString(5, employeeDTO.getAddress());


        return pstmt.executeUpdate() > 0 ? " Employee Saved Successfully" : " Employee Save Failed";
    }
    public String updateEmployee(EmployeeDTO employeeDTO) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = " UPDATE Employee SET Employee_ID = ?,Name = ?,Phone = ?,Email = ?,Address =?  WHERE Employee_ID = ?";

        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, employeeDTO.getEmployee_ID());
        pstm.setString(2, employeeDTO.getName());
        pstm.setString(3, employeeDTO.getPhone());
        pstm.setString(4, employeeDTO.getEmail());
        pstm.setString(5, employeeDTO.getAddress());
        pstm.setInt(6, employeeDTO.getEmployee_ID());

        return pstm.executeUpdate()>0?"Employee Update Successfully":"Employee Update Failed";

    }


    public String deleteEmployee(EmployeeDTO employeeDTO) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "DELETE FROM Employee WHERE Employee_ID = ?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, employeeDTO.getEmployee_ID());

        return pstm.executeUpdate() > 0 ? "Employee Deleted Successfully" : " Employee Delete Failed";
    }


    public ArrayList<EmployeeDTO> getAllEmployee() throws Exception {

        ArrayList<EmployeeDTO> list = new ArrayList<>();

        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "SELECT * FROM Employee";
        PreparedStatement pstm = conn.prepareStatement(sql);

        ResultSet rst = pstm.executeQuery();

        while (rst.next()) {
            EmployeeDTO employeeDTO = new EmployeeDTO();
            employeeDTO.setEmployee_ID(rst.getInt("Employee_ID"));
            employeeDTO.setName(rst.getString("Name"));
            employeeDTO.setPhone(rst.getString("Phone"));
            employeeDTO.setEmail(rst.getString("Email"));
            employeeDTO.setAddress(rst.getString("Address"));
            list.add(employeeDTO);
        }
        return list;
    }

    public ArrayList<EmployeeDTO> getEmployeeByName(String name) throws Exception {
        ArrayList<EmployeeDTO> list = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "SELECT * FROM Employee WHERE Name LIKE ?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setString(1, "%"+name+"%");
        ResultSet rst = pstm.executeQuery();
        while (rst.next()) {
            EmployeeDTO employeeDTO = new EmployeeDTO();

        }
        return null;
    }
    
    
     public void printReport()throws SQLException , JRException, ClassNotFoundException{
        
        Connection conn = DBConnection.getInstance().getConnection();
        
        InputStream inputStream = getClass().getResourceAsStream("/lk/ijse/WoodCeylon/report/EmployeeReport.jrxml" );
        JasperReport jr =JasperCompileManager.compileReport(inputStream);
        
        JasperPrint jp = JasperFillManager.fillReport(jr, null , conn);
        
        JasperViewer.viewReport(jp, false);
    
    }


}

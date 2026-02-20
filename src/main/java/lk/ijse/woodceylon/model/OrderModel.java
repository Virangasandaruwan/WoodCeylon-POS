package lk.ijse.woodceylon.model;

import java.io.InputStream;
import lk.ijse.woodceylon.db.DBConnection;
import lk.ijse.woodceylon.dto.OrderDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;
import lk.ijse.woodceylon.dto.OrderDetailsDTO;
import lk.ijse.woodceylon.dto.OrderItemDTO;
import lk.ijse.woodceylon.dto.ProductDTO;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class OrderModel {

    public String addOrder(OrderDTO orderDTO) throws Exception {

        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "insert into Order_Product (Order_ID, Customer_ID, Order_Date) values(?,?,?)";

        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, orderDTO.getOrder_ID());
        pstm.setInt(2, orderDTO.getCustomer_ID());
        pstm.setDate(3, java.sql.Date.valueOf(orderDTO.getOrder_Date()));

        return pstm.executeUpdate() > 0 ? " Order add success" : "Order add fail";
    }

    public String updateOrder(OrderDTO orderDTO) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "update Order_Product set Order_Date=? where Order_ID=?";

        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, orderDTO.getOrder_ID());
        pstm.setInt(2, orderDTO.getCustomer_ID());
        pstm.setDate(3, java.sql.Date.valueOf(orderDTO.getOrder_Date()));

        return pstm.executeUpdate() > 0 ? " Order update success" : "Order Update fail";

    }

    public String deleteOrder(int order_ID) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "DELETE FROM Order_Product WHERE Order_ID=?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, order_ID);

        return pstm.executeUpdate() > 0 ? " Order delete success" : "Order delete fail";
    }

    public ArrayList<OrderDTO> getAllOrders() throws Exception {

        ArrayList<OrderDTO> orders = new ArrayList<>();

        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "SELECT * FROM Order_Product";
        PreparedStatement pstm = conn.prepareStatement(sql);

        ResultSet rst = pstm.executeQuery();
        LocalDate orderDate = rst.getDate("Order_Date").toLocalDate();

        while (rst.next()) {
            orders.add(new OrderDTO(
                    rst.getInt("Order_ID"),
                    rst.getInt("Customer_ID"),
                    rst.getDate("Order_Date").toLocalDate()
            ));
        }
        return orders;

    }

    public OrderDTO searchOrder(int order_ID) throws Exception {

        Connection conn = DBConnection.getInstance().getConnection();
        String sql = "SELECT * FROM Order_Product WHERE Order_ID=?";
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, order_ID);

        ResultSet rst = pstm.executeQuery();
        LocalDate orderDate = rst.getDate("Order_Date").toLocalDate();

        if (rst.next()) {
            return new OrderDTO(
                    rst.getInt("Order_ID"),
                    rst.getInt("Customer_ID"),
                    rst.getDate("Order_Date").toLocalDate()
            );
        }
        return null;
    }

    public ProductDTO searchProduct(int id) throws SQLException, ClassNotFoundException {
        if (id <= 0) {
            return null;
        }

        String sql = "SELECT * FROM Product WHERE Product_ID = ?";
        try (Connection connection = DBConnection.getInstance().getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ProductDTO(
                            rs.getInt("Product_ID"),
                            rs.getString("Name"),
                            rs.getString("Description"),
                            rs.getString("Price"),
                            rs.getInt("Supplier_ID"),
                            rs.getInt("Qty")
                    );
                }
            }
        }
        return null;
    }

    public int placeOrder(OrderDTO orderDTO) throws Exception {
        Connection conn = DBConnection.getInstance().getConnection();
        conn.setAutoCommit(false);

        try {
            String headerSql = "INSERT INTO `order` (Customer_ID, Order_Date) VALUES (?, ?)";
            PreparedStatement pstmHeader = conn.prepareStatement(headerSql, Statement.RETURN_GENERATED_KEYS);
            pstmHeader.setInt(1, orderDTO.getCustomer_ID());
            pstmHeader.setDate(2, java.sql.Date.valueOf(orderDTO.getOrder_Date()));

            if (pstmHeader.executeUpdate() == 0) {
                conn.rollback();
                return -1;
            }

            ResultSet rs = pstmHeader.getGeneratedKeys();
            if (!rs.next()) {
                conn.rollback();
                return -1;
            }
            int orderId = rs.getInt(1);

            String itemSql = "INSERT INTO Order_Product (Order_ID, Product_ID, Quantity) VALUES (?, ?, ?)";
            PreparedStatement pstmItem = conn.prepareStatement(itemSql);

            String updateStockSql = "UPDATE Product SET Qty = Qty - ? WHERE Product_ID = ? AND Qty >= ?";
            PreparedStatement pstmStock = conn.prepareStatement(updateStockSql);

            for (OrderItemDTO item : orderDTO.getOrderItems()) {
                pstmItem.setInt(1, orderId);
                pstmItem.setInt(2, item.getItemId());
                pstmItem.setInt(3, item.getQty());
                pstmItem.addBatch();

                pstmStock.setInt(1, item.getQty());
                pstmStock.setInt(2, item.getItemId());
                pstmStock.setInt(3, item.getQty());
                pstmStock.addBatch();
            }

            int[] itemResults = pstmItem.executeBatch();
            int[] stockResults = pstmStock.executeBatch();

            for (int res : stockResults) {
                if (res == 0) {
                    conn.rollback();
                    throw new SQLException("Not enough stock for some items!");
                }
            }

            conn.commit();
            return orderId;

        } catch (Exception e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }

    public ArrayList<OrderDetailsDTO> getAllOrderDetails() throws Exception {
        ArrayList<OrderDetailsDTO> allDetails = new ArrayList<>();

        String sql = "SELECT o.Order_ID, o.Customer_ID, o.Order_Date, p.Product_ID, p.Name AS Product_Name, op.Quantity "
                + "FROM `order` o "
                + "JOIN Order_Product op ON o.Order_ID = op.Order_ID "
                + "JOIN Product p ON op.Product_ID = p.Product_ID "
                + "ORDER BY o.Order_ID DESC";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();

        while (rst.next()) {
            allDetails.add(new OrderDetailsDTO(
                    rst.getInt("Order_ID"),
                    rst.getInt("Customer_ID"),
                    rst.getString("Order_Date"),
                    rst.getInt("Product_ID"),
                    rst.getString("Product_Name"),
                    rst.getInt("Quantity")
            ));
        }
        return allDetails;
    }

    public void printReport() throws SQLException, JRException, ClassNotFoundException {

        Connection conn = DBConnection.getInstance().getConnection();

        InputStream inputStream = getClass().getResourceAsStream("/lk/ijse/WoodCeylon/report/CompleatedOrders.jrxml");
        JasperReport jr = JasperCompileManager.compileReport(inputStream);

        JasperPrint jp = JasperFillManager.fillReport(jr, null, conn);

        JasperViewer.viewReport(jp, false);

    }

    public double getTotalEarnings() throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(op.Quantity * CAST(p.Price AS DECIMAL(10,2))) FROM Order_Product op JOIN Product p ON op.Product_ID = p.Product_ID";
        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();
        if (rst.next()) {
            return rst.getDouble(1);
        }
        return 0;
    }

    public int getTotalItemsSold() throws SQLException, ClassNotFoundException {
        String sql = "SELECT SUM(Quantity) FROM Order_Product";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();

        if (rst.next()) {
            return rst.getInt(1);
        }
        return 0;
    }

    public String getTopSellingItem() throws SQLException, ClassNotFoundException {
        String sql = "SELECT p.Name FROM Order_Product op "
                + "JOIN Product p ON op.Product_ID = p.Product_ID "
                + "GROUP BY op.Product_ID "
                + "ORDER BY SUM(op.Quantity) DESC LIMIT 1";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();

        if (rst.next()) {
            return rst.getString(1);
        }
        return "No Sales Yet";
    }

    public ObservableList<PieChart.Data> getPieChartData() throws SQLException, ClassNotFoundException {
        String sql = "SELECT p.Name, SUM(op.Quantity) AS qty "
                + "FROM Order_Product op "
                + "JOIN Product p ON op.Product_ID = p.Product_ID "
                + "GROUP BY p.Product_ID";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();

        while (rst.next()) {
            data.add(new PieChart.Data(rst.getString("Name"), rst.getDouble("qty")));
        }
        return data;
    }

    public int getTotalCustomers() throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) FROM Customer";
        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();
        if (rst.next()) {
            return rst.getInt(1);
        }
        return 0;
    }

    public int getTotalSuppliers() throws SQLException, ClassNotFoundException {
        String sql = "SELECT COUNT(*) FROM Supplier";
        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();
        if (rst.next()) {
            return rst.getInt(1);
        }
        return 0;
    }

    public ObservableList<String> getLowStockItems() throws SQLException, ClassNotFoundException {
        String sql = "SELECT Name, Qty FROM Product WHERE Qty < 5";
        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();

        ObservableList<String> lowStockList = FXCollections.observableArrayList();
        while (rst.next()) {
            lowStockList.add(rst.getString("Name") + " (Qty: " + rst.getInt("Qty") + ")");
        }
        return lowStockList;
    }

    public boolean cancelOrder(int orderId, int productId, int qty) throws SQLException, ClassNotFoundException {
        Connection conn = DBConnection.getInstance().getConnection();
        conn.setAutoCommit(false);

        try {

            String sqlDelete = "DELETE FROM Order_Product WHERE Order_ID = ? AND Product_ID = ?";
            PreparedStatement pstmDelete = conn.prepareStatement(sqlDelete);
            pstmDelete.setInt(1, orderId);
            pstmDelete.setInt(2, productId);

            String sqlUpdateStock = "UPDATE Product SET Qty = Qty + ? WHERE Product_ID = ?";
            PreparedStatement pstmUpdate = conn.prepareStatement(sqlUpdateStock);
            pstmUpdate.setInt(1, qty);
            pstmUpdate.setInt(2, productId);

            boolean isDeleted = pstmDelete.executeUpdate() > 0;
            boolean isStockUpdated = pstmUpdate.executeUpdate() > 0;

            if (isDeleted && isStockUpdated) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public ArrayList<OrderDTO> getAllOrdersGrouped() throws Exception {
        ArrayList<OrderDTO> orders = new ArrayList<>();

        String sql = "SELECT o.Order_ID, o.Customer_ID, o.Order_Date, SUM(op.Quantity * CAST(p.Price AS DECIMAL(10,2))) as Total "
                + "FROM `order` o "
                + "JOIN Order_Product op ON o.Order_ID = op.Order_ID "
                + "JOIN Product p ON op.Product_ID = p.Product_ID "
                + "GROUP BY o.Order_ID "
                + "ORDER BY o.Order_ID DESC";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        ResultSet rst = pstm.executeQuery();

        while (rst.next()) {
            
            orders.add(new OrderDTO(
                    rst.getInt("Order_ID"),
                    rst.getInt("Customer_ID"),
                    rst.getDate("Order_Date").toLocalDate()
            ));
        }
        return orders;
    }

    public ArrayList<OrderDetailsDTO> getOrderItemsByOrderId(int orderId) throws SQLException, ClassNotFoundException {
        String sql = "SELECT op.Order_ID, o.Customer_ID, o.Order_Date, op.Product_ID, p.Name AS Product_Name, op.Quantity "
                + "FROM Order_Product op "
                + "JOIN `order` o ON op.Order_ID = o.Order_ID "
                + "JOIN Product p ON op.Product_ID = p.Product_ID "
                + "WHERE op.Order_ID = ?";

        Connection conn = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = conn.prepareStatement(sql);
        pstm.setInt(1, orderId);
        ResultSet rst = pstm.executeQuery();

        ArrayList<OrderDetailsDTO> list = new ArrayList<>();
        while (rst.next()) {
            list.add(new OrderDetailsDTO(
                    rst.getInt("Order_ID"),
                    rst.getInt("Customer_ID"),
                    rst.getString("Order_Date"),
                    rst.getInt("Product_ID"),
                    rst.getString("Product_Name"),
                    rst.getInt("Quantity")
            ));
        }
        return list;
    }

}

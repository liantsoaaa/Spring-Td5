package com.example.td5spring.repository;

import com.example.td5spring.dto.StockMovementRequest;
import com.example.td5spring.entity.StockMovement;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Repository
public class StockMovementRepository {

    private final DataSource ds;

    public StockMovementRepository(DataSource ds) { this.ds = ds; }

    public List<StockMovement> findByIngredientIdBetween(int ingredientId, Instant from, Instant to)
            throws SQLException {
        String sql = "SELECT id, movement_date, unit, quantity, type " +
                "FROM stock_movement " +
                "WHERE id_ingredient = ? " +
                "AND movement_date >= ? AND movement_date <= ?";
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ingredientId);
            ps.setTimestamp(2, Timestamp.from(from));
            ps.setTimestamp(3, Timestamp.from(to));
            try (ResultSet rs = ps.executeQuery()) {
                List<StockMovement> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(new StockMovement(
                            rs.getInt("id"),
                            rs.getTimestamp("movement_date").toInstant(),
                            rs.getString("unit"),
                            rs.getDouble("quantity"),
                            rs.getString("type")
                    ));
                }
                return list;
            }
        }
    }

    public List<StockMovement> insertAll(int ingredientId, List<StockMovementRequest> movements)
            throws SQLException {
        String sql = "INSERT INTO stock_movement (id_ingredient, movement_date, unit, quantity, type) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id, movement_date, unit, quantity, type";
        List<StockMovement> created = new ArrayList<>();
        try (Connection conn = ds.getConnection()) {
            for (StockMovementRequest m : movements) {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, ingredientId);
                    ps.setTimestamp(2, Timestamp.from(Instant.now()));
                    ps.setString(3, m.getUnit());
                    ps.setDouble(4, m.getQuantity());
                    ps.setString(5, m.getType());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            created.add(new StockMovement(
                                    rs.getInt("id"),
                                    rs.getTimestamp("movement_date").toInstant(),
                                    rs.getString("unit"),
                                    rs.getDouble("quantity"),
                                    rs.getString("type")
                            ));
                        }
                    }
                }
            }
        }
        return created;
    }
}
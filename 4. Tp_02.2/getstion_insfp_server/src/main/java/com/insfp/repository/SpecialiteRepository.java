package com.insfp.repository;

import com.insfp.config.DatabaseConfig;
import com.insfp.model.Specialite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SpecialiteRepository {

    private static final String SELECT_ALL =
            "SELECT id, nom, code FROM specialites ORDER BY id";

    private static final String SELECT_BY_ID =
            "SELECT id, nom, code FROM specialites WHERE id = ?";

    private static final String INSERT =
            "INSERT INTO specialites (nom, code) VALUES (?, ?)";

    private static final String UPDATE =
            "UPDATE specialites SET nom = ?, code = ? WHERE id = ?";

    private static final String DELETE =
            "DELETE FROM specialites WHERE id = ?";

    private static final String COUNT_BY_NOM =
            "SELECT COUNT(*) FROM specialites WHERE nom = ? AND id <> ?";

    private static final String COUNT_BY_CODE =
            "SELECT COUNT(*) FROM specialites WHERE code = ? AND id <> ?";

    public List<Specialite> findAll() throws SQLException {
        List<Specialite> specialites = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                specialites.add(map(resultSet));
            }
        }

        return specialites;
    }

    public Optional<Specialite> findById(int id) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(map(resultSet));
                }
                return Optional.empty();
            }
        }
    }

    public int create(Specialite specialite) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, specialite.getNom());
            statement.setString(2, specialite.getCode());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                throw new SQLException("Creating specialite failed: no generated ID returned");
            }
        }
    }

    public boolean update(Specialite specialite) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE)) {

            statement.setString(1, specialite.getNom());
            statement.setString(2, specialite.getCode());
            statement.setInt(3, specialite.getId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean existsByNom(String nom, int excludedId) throws SQLException {
        return exists(COUNT_BY_NOM, nom, excludedId);
    }

    public boolean existsByCode(String code, int excludedId) throws SQLException {
        return exists(COUNT_BY_CODE, code, excludedId);
    }

    private boolean exists(String sql, String value, int excludedId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, value);
            statement.setInt(2, excludedId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    private Specialite map(ResultSet resultSet) throws SQLException {
        return new Specialite(
                resultSet.getInt("id"),
                resultSet.getString("nom"),
                resultSet.getString("code")
        );
    }
}

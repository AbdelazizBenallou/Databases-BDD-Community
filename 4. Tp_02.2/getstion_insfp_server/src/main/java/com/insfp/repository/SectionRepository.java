package com.insfp.repository;

import com.insfp.config.DatabaseConfig;
import com.insfp.model.Section;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SectionRepository {

    private static final String SELECT_ALL =
            "SELECT id, numero, specialite_id FROM sections ORDER BY id";

    private static final String SELECT_BY_ID =
            "SELECT id, numero, specialite_id FROM sections WHERE id = ?";

    private static final String SELECT_BY_SPECIALITE =
            "SELECT id, numero, specialite_id FROM sections WHERE specialite_id = ? ORDER BY numero";

    private static final String INSERT =
            "INSERT INTO sections (numero, specialite_id) VALUES (?, ?)";

    private static final String UPDATE =
            "UPDATE sections SET numero = ?, specialite_id = ? WHERE id = ?";

    private static final String DELETE =
            "DELETE FROM sections WHERE id = ?";

    private static final String COUNT_BY_NUMERO_AND_SPECIALITE =
            "SELECT COUNT(*) FROM sections WHERE numero = ? AND specialite_id = ? AND id <> ?";

    private static final String COUNT_BY_SPECIALITE =
            "SELECT COUNT(*) FROM sections WHERE specialite_id = ?";

    public List<Section> findAll() throws SQLException {
        List<Section> sections = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                sections.add(map(resultSet));
            }
        }

        return sections;
    }

    public Optional<Section> findById(int id) throws SQLException {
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

    public List<Section> findBySpecialiteId(int specialiteId) throws SQLException {
        List<Section> sections = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_SPECIALITE)) {

            statement.setInt(1, specialiteId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sections.add(map(resultSet));
                }
            }
        }

        return sections;
    }

    public int create(Section section) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, section.getNumero());
            statement.setInt(2, section.getSpecialiteId());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                throw new SQLException("Creating section failed: no generated ID returned");
            }
        }
    }

    public boolean update(Section section) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE)) {

            statement.setInt(1, section.getNumero());
            statement.setInt(2, section.getSpecialiteId());
            statement.setInt(3, section.getId());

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

    public boolean existsByNumeroAndSpecialite(
            int numero, int specialiteId, int excludedId) throws SQLException {

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     COUNT_BY_NUMERO_AND_SPECIALITE)) {

            statement.setInt(1, numero);
            statement.setInt(2, specialiteId);
            statement.setInt(3, excludedId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    public boolean existsBySpecialiteId(int specialiteId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_BY_SPECIALITE)) {

            statement.setInt(1, specialiteId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    private Section map(ResultSet resultSet) throws SQLException {
        return new Section(
                resultSet.getInt("id"),
                resultSet.getInt("numero"),
                resultSet.getInt("specialite_id")
        );
    }
}

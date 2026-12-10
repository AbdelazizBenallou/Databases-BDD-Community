package com.insfp.repository;

import com.insfp.config.DatabaseConfig;
import com.insfp.model.Groupe;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupeRepository {

    private static final String SELECT_ALL =
            "SELECT id, nom, section_id FROM groupes ORDER BY id";

    private static final String SELECT_BY_ID =
            "SELECT id, nom, section_id FROM groupes WHERE id = ?";

    private static final String SELECT_BY_SECTION =
            "SELECT id, nom, section_id FROM groupes WHERE section_id = ? ORDER BY nom";

    private static final String INSERT =
            "INSERT INTO groupes (nom, section_id) VALUES (?, ?)";

    private static final String UPDATE =
            "UPDATE groupes SET nom = ?, section_id = ? WHERE id = ?";

    private static final String DELETE =
            "DELETE FROM groupes WHERE id = ?";

    private static final String COUNT_BY_NOM_AND_SECTION =
            "SELECT COUNT(*) FROM groupes WHERE nom = ? AND section_id = ? AND id <> ?";

    private static final String COUNT_BY_SECTION =
            "SELECT COUNT(*) FROM groupes WHERE section_id = ?";

    public List<Groupe> findAll() throws SQLException {
        List<Groupe> groupes = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                groupes.add(map(resultSet));
            }
        }

        return groupes;
    }

    public Optional<Groupe> findById(int id) throws SQLException {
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

    public List<Groupe> findBySectionId(int sectionId) throws SQLException {
        List<Groupe> groupes = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_SECTION)) {

            statement.setInt(1, sectionId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    groupes.add(map(resultSet));
                }
            }
        }

        return groupes;
    }

    public int create(Groupe groupe) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, groupe.getNom());
            statement.setInt(2, groupe.getSectionId());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                throw new SQLException("Creating groupe failed: no generated ID returned");
            }
        }
    }

    public boolean update(Groupe groupe) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE)) {

            statement.setString(1, groupe.getNom());
            statement.setInt(2, groupe.getSectionId());
            statement.setInt(3, groupe.getId());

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

    public boolean existsByNomAndSection(
            String nom, int sectionId, int excludedId) throws SQLException {

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     COUNT_BY_NOM_AND_SECTION)) {

            statement.setString(1, nom);
            statement.setInt(2, sectionId);
            statement.setInt(3, excludedId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    public boolean existsBySectionId(int sectionId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_BY_SECTION)) {

            statement.setInt(1, sectionId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    private Groupe map(ResultSet resultSet) throws SQLException {
        return new Groupe(
                resultSet.getInt("id"),
                resultSet.getString("nom"),
                resultSet.getInt("section_id")
        );
    }
}

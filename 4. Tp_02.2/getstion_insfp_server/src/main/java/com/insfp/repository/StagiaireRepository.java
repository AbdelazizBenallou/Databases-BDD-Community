package com.insfp.repository;

import com.insfp.config.DatabaseConfig;
import com.insfp.model.Stagiaire;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StagiaireRepository {

    private static final String SELECT_BASE =
            "SELECT st.id, st.nom, st.prenom, st.sexe, st.date_naissance, " +
            "st.adresse, st.telephone, st.email, st.date_inscription, st.groupe_id, " +
            "g.nom AS groupe_nom, s.numero AS section_numero, " +
            "sp.nom AS specialite_nom, sp.code AS specialite_code " +
            "FROM stagiaires st " +
            "JOIN groupes g ON g.id = st.groupe_id " +
            "JOIN sections s ON s.id = g.section_id " +
            "JOIN specialites sp ON sp.id = s.specialite_id ";

    private static final String SELECT_ALL =
            SELECT_BASE + "ORDER BY st.id";

    private static final String SELECT_BY_ID =
            SELECT_BASE + "WHERE st.id = ?";

    private static final String INSERT =
            "INSERT INTO stagiaires (nom, prenom, sexe, date_naissance, adresse, " +
            "telephone, email, date_inscription, groupe_id) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE =
            "UPDATE stagiaires SET nom = ?, prenom = ?, sexe = ?, date_naissance = ?, " +
            "adresse = ?, telephone = ?, email = ?, date_inscription = ?, groupe_id = ? " +
            "WHERE id = ?";

    private static final String DELETE =
            "DELETE FROM stagiaires WHERE id = ?";

    private static final String COUNT_BY_GROUPE =
            "SELECT COUNT(*) FROM stagiaires WHERE groupe_id = ?";

    public List<Stagiaire> findAll() throws SQLException {
        List<Stagiaire> stagiaires = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                stagiaires.add(map(resultSet));
            }
        }

        return stagiaires;
    }

    public Optional<Stagiaire> findById(int id) throws SQLException {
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

    public int create(Stagiaire stagiaire) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     INSERT, Statement.RETURN_GENERATED_KEYS)) {

            bindStagiaire(statement, stagiaire, 1);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                throw new SQLException("Creating stagiaire failed: no generated ID returned");
            }
        }
    }

    public boolean update(Stagiaire stagiaire) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE)) {

            int nextIndex = bindStagiaire(statement, stagiaire, 1);
            statement.setInt(nextIndex, stagiaire.getId());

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

    public boolean existsByGroupeId(int groupeId) throws SQLException {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_BY_GROUPE)) {

            statement.setInt(1, groupeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    private int bindStagiaire(
            PreparedStatement statement, Stagiaire stagiaire, int startIndex) throws SQLException {

        int index = startIndex;

        statement.setString(index++, stagiaire.getNom());
        statement.setString(index++, stagiaire.getPrenom());
        statement.setString(index++, stagiaire.getSexe());

        if (stagiaire.getDateNaissance() == null) {
            statement.setNull(index++, Types.DATE);
        } else {
            statement.setDate(index++, Date.valueOf(stagiaire.getDateNaissance()));
        }

        statement.setString(index++, stagiaire.getAdresse());
        statement.setString(index++, stagiaire.getTelephone());
        statement.setString(index++, stagiaire.getEmail());
        statement.setDate(index++, Date.valueOf(stagiaire.getDateInscription()));
        statement.setInt(index++, stagiaire.getGroupeId());

        return index;
    }

    private Stagiaire map(ResultSet resultSet) throws SQLException {
        Stagiaire stagiaire = new Stagiaire(
                resultSet.getInt("id"),
                resultSet.getString("nom"),
                resultSet.getString("prenom"),
                resultSet.getString("sexe"),
                toLocalDate(resultSet.getDate("date_naissance")),
                resultSet.getString("adresse"),
                resultSet.getString("telephone"),
                resultSet.getString("email"),
                toLocalDate(resultSet.getDate("date_inscription")),
                resultSet.getInt("groupe_id")
        );

        stagiaire.setGroupeNom(resultSet.getString("groupe_nom"));
        stagiaire.setSectionNumero(resultSet.getInt("section_numero"));
        stagiaire.setSpecialiteNom(resultSet.getString("specialite_nom"));
        stagiaire.setSpecialiteCode(resultSet.getString("specialite_code"));

        return stagiaire;
    }

    private LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }
}

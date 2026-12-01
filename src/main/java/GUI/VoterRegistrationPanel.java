package GUI;

import Database.DBConnection;
import Services.VoterService;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.*;
import javax.swing.border.LineBorder;

public class VoterRegistrationPanel extends JFrame implements ActionListener {

    private JTextField fname, lname, birthdate, user, email;
    private JPasswordField pass;
    private JLabel regis, name1, name2, birthdate1, user1, email1, pass1;
    private JButton sign, clear, backButton;
    private JPanel panel;

    public VoterRegistrationPanel() {

        setTitle("Online Voting System");
        setSize(500, 650);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(
                new Color(230, 242, 255));

        panel = new JPanel();
        panel.setBounds(20, 20, 445, 565);
        panel.setBackground(Color.WHITE);
        panel.setLayout(null);
        panel.setBorder(new LineBorder(
                new Color(190, 215, 240), 1));
        add(panel);

        regis = new JLabel("REGISTRATION FORM");
        regis.setBounds(0, 20, 445, 40);
        regis.setHorizontalAlignment(SwingConstants.CENTER);
        regis.setFont(new Font("Arial", Font.BOLD, 24));
        regis.setForeground(new Color(31, 58, 95));
        panel.add(regis);

        name1 = new JLabel("First Name:");
        name1.setBounds(35, 85, 100, 30);
        name1.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(name1);

        fname = new JTextField();
        fname.setBounds(145, 85, 265, 32);
        styleField(fname);
        placeholder(fname, "First Name");
        panel.add(fname);

        name2 = new JLabel("Last Name:");
        name2.setBounds(35, 135, 100, 30);
        name2.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(name2);

        lname = new JTextField();
        lname.setBounds(145, 135, 265, 32);
        styleField(lname);
        placeholder(lname, "Last Name");
        panel.add(lname);

        birthdate1 = new JLabel("Birthdate:");
        birthdate1.setBounds(35, 185, 100, 30);
        birthdate1.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(birthdate1);

        birthdate = new JTextField();
        birthdate.setBounds(145, 185, 265, 32);
        styleField(birthdate);
        placeholder(birthdate, "YYYY-MM-DD");
        panel.add(birthdate);

        user1 = new JLabel("Username:");
        user1.setBounds(35, 235, 100, 30);
        user1.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(user1);

        user = new JTextField();
        user.setBounds(145, 235, 265, 32);
        styleField(user);
        placeholder(user, "Username");
        panel.add(user);

        email1 = new JLabel("Email:");
        email1.setBounds(35, 285, 100, 30);
        email1.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(email1);

        email = new JTextField();
        email.setBounds(145, 285, 265, 32);
        styleField(email);
        placeholder(email, "Email");
        panel.add(email);

        pass1 = new JLabel("Password:");
        pass1.setBounds(35, 335, 100, 30);
        pass1.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(pass1);

        pass = new JPasswordField();
        pass.setBounds(145, 335, 265, 32);
        styleField(pass);
        passwordPlaceholder();
        panel.add(pass);

        sign = new JButton("Sign Up");
        sign.setBounds(35, 415, 115, 40);
        sign.setFont(new Font("Arial", Font.BOLD, 14));
        sign.setBackground(new Color(52, 122, 183));
        sign.setForeground(Color.WHITE);
        sign.setFocusPainted(false);
        panel.add(sign);

        clear = new JButton("Clear");
        clear.setBounds(165, 415, 105, 40);
        clear.setFont(new Font("Arial", Font.BOLD, 14));
        clear.setBackground(new Color(225, 230, 237));
        clear.setForeground(new Color(40, 50, 65));
        clear.setFocusPainted(false);
        panel.add(clear);

        backButton = new JButton("Back to Login");
        backButton.setBounds(285, 415, 125, 40);
        backButton.setFont(new Font("Arial", Font.PLAIN, 12));
        backButton.setBackground(new Color(207, 229, 252));
        backButton.setForeground(new Color(25, 75, 125));
        backButton.setFocusPainted(false);
        panel.add(backButton);

        sign.addActionListener(this);
        clear.addActionListener(this);
        backButton.addActionListener(this);
    }

    private void styleField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(new LineBorder(
                new Color(190, 200, 213), 1));
        field.setBackground(new Color(247, 250, 255));
    }

    private void placeholder(JTextField field, String text) {

        field.setText(text);
        field.setForeground(Color.GRAY);

        field.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {

                if (field.getText().equals(text)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {

                if (field.getText().isEmpty()) {
                    field.setText(text);
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }

    private void passwordPlaceholder() {

        pass.setEchoChar((char) 0);
        pass.setText("Password");
        pass.setForeground(Color.GRAY);

        pass.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {

                if (pass.getForeground().equals(Color.GRAY)) {
                    pass.setText("");
                    pass.setEchoChar('\u2022');
                    pass.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {

                if (pass.getPassword().length == 0) {
                    pass.setEchoChar((char) 0);
                    pass.setText("Password");
                    pass.setForeground(Color.GRAY);
                }
            }
        });
    }

    private String generateVoterID(Connection con)
            throws SQLException {

        String sql =
                "SELECT COALESCE(MAX(CAST(SUBSTRING(voter_id, 2) "
                + "AS UNSIGNED)), 0) + 1 AS next_id "
                + "FROM voters "
                + "WHERE voter_id REGEXP '^V[0-9]+$'";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                int nextID = rs.getInt("next_id");
                return String.format("V%03d", nextID);
            }
        }

        throw new SQLException("Unable to generate voter ID.");
    }

    private void registerVoter() {

        String firstName = fname.getText().trim();
        String lastName = lname.getText().trim();
        String birthDate = birthdate.getText().trim();
        String username = user.getText().trim();
        String emailAddress = email.getText().trim();

        char[] password = pass.getPassword();

        if (firstName.isEmpty() || firstName.equals("First Name")
                || lastName.isEmpty() || lastName.equals("Last Name")
                || birthDate.isEmpty() || birthDate.equals("YYYY-MM-DD")
                || username.isEmpty() || username.equals("Username")
                || emailAddress.isEmpty() || emailAddress.equals("Email")
                || password.length == 0
                || pass.getForeground().equals(Color.GRAY)) {

            JOptionPane.showMessageDialog(this,
                    "Please complete all fields.");

            java.util.Arrays.fill(password, '\0');
            return;
        }

        java.time.LocalDate parsedDate;

        try {

            parsedDate = java.time.LocalDate.parse(birthDate);

            if (parsedDate.isAfter(java.time.LocalDate.now())) {

                JOptionPane.showMessageDialog(this,
                        "Birthdate cannot be in the future.");

                java.util.Arrays.fill(password, '\0');
                return;
            }

        } catch (java.time.format.DateTimeParseException ex) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a valid birthdate in YYYY-MM-DD format.");

            java.util.Arrays.fill(password, '\0');
            return;
        }

        java.sql.Date sqlBirthdate =
                java.sql.Date.valueOf(parsedDate);

        if (!emailAddress.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.");

            java.util.Arrays.fill(password, '\0');
            return;
        }

        if (password.length < 8) {

            JOptionPane.showMessageDialog(this,
                    "Password must contain at least 8 characters.");

            java.util.Arrays.fill(password, '\0');
            return;
        }

        String fullName = firstName + " " + lastName;

        String accountSQL =
                "INSERT INTO accounts "
                + "(full_name, username, email, password_hash, role) "
                + "VALUES (?, ?, ?, SHA2(?, 256), 'VOTER')";

        String voterSQL =
                "INSERT INTO voters "
                + "(voter_id, account_id, first_name, last_name, "
                + "birthdate, email, registered) "
                + "VALUES (?, ?, ?, ?, ?, ?, 1)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {

                JOptionPane.showMessageDialog(this,
                        "Database connection failed.");
                return;
            }

            con.setAutoCommit(false);

            try {

                int accountId;

                try (PreparedStatement ps = con.prepareStatement(
                        accountSQL, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, fullName);
                    ps.setString(2, username);
                    ps.setString(3, emailAddress);
                    ps.setString(4, new String(password));

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {
                            accountId = rs.getInt(1);
                        } else {
                            throw new SQLException(
                                    "Unable to retrieve account ID.");
                        }
                    }
                }

                String voterId = generateVoterID(con);

                try (PreparedStatement ps =
                        con.prepareStatement(voterSQL)) {

                    ps.setString(1, voterId);
                    ps.setInt(2, accountId);
                    ps.setString(3, firstName);
                    ps.setString(4, lastName);
                    ps.setDate(5, sqlBirthdate);
                    ps.setString(6, emailAddress);

                    ps.executeUpdate();
                }

                con.commit();

                try {

                    VoterService voterService = new VoterService();
                    voterService.refreshVoters();

                } catch (SQLException ex) {

                    JOptionPane.showMessageDialog(this,
                            "Registration was successful, but voter "
                            + "verification data could not be refreshed. "
                            + "It will reload later.");
                }

                JOptionPane.showMessageDialog(this,
                        "Registration successful!\n"
                        + "Your Voter ID is: " + voterId
                        + "\nYou can now log in.");

                LoginPanel login = new LoginPanel();
                login.setVisible(true);
                this.dispose();

            } catch (SQLException ex) {

                con.rollback();

                if ("23000".equals(ex.getSQLState())) {

                    JOptionPane.showMessageDialog(this,
                            "Username, email, or voter ID already exists.");

                } else {

                    JOptionPane.showMessageDialog(this,
                            "Registration error: " + ex.getMessage());
                }

            } finally {

                con.setAutoCommit(true);
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Database error: " + ex.getMessage());

        } finally {

            java.util.Arrays.fill(password, '\0');
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == clear) {

            fname.setText("First Name");
            lname.setText("Last Name");
            birthdate.setText("YYYY-MM-DD");
            user.setText("Username");
            email.setText("Email");

            fname.setForeground(Color.GRAY);
            lname.setForeground(Color.GRAY);
            birthdate.setForeground(Color.GRAY);
            user.setForeground(Color.GRAY);
            email.setForeground(Color.GRAY);

            pass.setText("Password");
            pass.setEchoChar((char) 0);
            pass.setForeground(Color.GRAY);

            fname.requestFocus();

        } else if (e.getSource() == sign) {

            registerVoter();

        } else if (e.getSource() == backButton) {

            LoginPanel login = new LoginPanel();
            login.setVisible(true);
            this.dispose();
        }
    }
}

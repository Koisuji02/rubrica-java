package it.turing.rubrica.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import it.turing.rubrica.model.User;
import it.turing.rubrica.service.AuthenticationService;

/**
 * EXTRA 2: finestra di login
 */

//! NOTE: stessa identica struttura di PersonEditorDialog (campi + bottone + getResult() che torna null se non si è concluso nulla), quindi riuso
public class LoginDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final int TEXT_FIELD_COLUMNS = 16;

    private final AuthenticationService authenticationService;

    private final JTextField usernameField = new JTextField(TEXT_FIELD_COLUMNS);
    private final JPasswordField passwordField = new JPasswordField(TEXT_FIELD_COLUMNS);

    private JButton loginButton;

    private User result;

    public LoginDialog(Window owner, AuthenticationService authenticationService) {
        super(owner, "Login", ModalityType.APPLICATION_MODAL);
        this.authenticationService = authenticationService;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initLayout();

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // user autenticato (o null se finestra è stata chiusa senza entrare)
    public User getResult() {
        return result;
    }

    private void initLayout() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        addFormRow(formPanel, 0, "Utente", usernameField);
        addFormRow(formPanel, 1, "Password", passwordField);

        loginButton = new JButton("LOGIN");
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onLogin();
            }
        });
        getRootPane().setDefaultButton(loginButton); // INVIO = login

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonPanel.add(loginButton);

        setLayout(new BorderLayout());
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    //? JPasswordField estende JTextField, quindi lo stesso metodo va bene per entrambi i campi
    private void addFormRow(JPanel panel, int row, String labelText, JTextField field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.LINE_END;
        labelConstraints.insets = new Insets(4, 4, 4, 8);
        panel.add(new JLabel(labelText + ":"), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1.0;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(4, 0, 4, 4);
        panel.add(field, fieldConstraints);
    }

    private void onLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        User user = authenticationService.authenticate(username, password);

        if (user == null) {
            //! messaggio volutamente generico: non dico "utente inesistente" o "password errata" altrimenti confermerei a un estraneo quali username esistono
            JOptionPane.showMessageDialog(this, "Login errato: utente o password non corretti.", "Accesso negato", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            passwordField.requestFocusInWindow();
            return; // la finestra resta aperta: si può riprovare
        }

        result = user;
        dispose(); // free della finestra: il chiamante (RubricaApp) leggerà getResult() e proseguirà con l'utente autenticato
    }
}

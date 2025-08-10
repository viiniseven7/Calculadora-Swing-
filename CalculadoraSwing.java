import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CalculadoraSwing extends JFrame implements ActionListener {

    private static final Color COR_FUNDO = new Color(45, 45, 45);
    private static final Color COR_VISOR_FUNDO = new Color(60, 60, 60);
    private static final Color COR_TEXTO_VISOR = Color.WHITE;
    private static final Color COR_BOTAO_NUMERO = new Color(80, 80, 80);
    private static final Color COR_BOTAO_OPERADOR = new Color(255, 159, 10);
    private static final Color COR_BOTAO_ESPECIAL = new Color(120, 120, 120);
    private static final Color COR_TEXTO_BOTAO = Color.WHITE;

    private JTextField visor;
    private double num1 = 0;
    private String operador = "";
    private boolean novaEntrada = true;

    public CalculadoraSwing() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // silent catch
        }

        setTitle("Calculadora Pro");
        setSize(320, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COR_FUNDO);

        initUI();
    }

    private void initUI() {
        visor = new JTextField("0");
        visor.setFont(new Font("Segoe UI", Font.BOLD, 48));
        visor.setHorizontalAlignment(JTextField.RIGHT);
        visor.setEditable(false);
        visor.setBackground(COR_VISOR_FUNDO);
        visor.setForeground(COR_TEXTO_VISOR);
        visor.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(visor, BorderLayout.NORTH);

        JPanel painelBotoes = new JPanel();
        painelBotoes.setLayout(new GridLayout(5, 4, 8, 8));
        painelBotoes.setBackground(COR_FUNDO);
        painelBotoes.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] botoes = {
            "C", "CE", "%", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            " ", "0", ".", "="
        };

        for (String texto : botoes) {
            if (texto.equals(" ")) {
                painelBotoes.add(new JLabel(""));
            } else {
                JButton botao = createStyledButton(texto);
                painelBotoes.add(botao);
            }
        }

        add(painelBotoes, BorderLayout.CENTER);
    }

    private JButton createStyledButton(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 20));
        botao.setForeground(COR_TEXTO_BOTAO);
        botao.setFocusPainted(false);
        botao.setBorder(null);
        botao.addActionListener(this);

        if ("=/*-+".contains(texto)) {
            botao.setBackground(COR_BOTAO_OPERADOR);
        } else if ("C CE %".contains(texto)) {
            botao.setBackground(COR_BOTAO_ESPECIAL);
        } else {
            botao.setBackground(COR_BOTAO_NUMERO);
        }

        botao.addMouseListener(new MouseAdapter() {
            Color originalColor = botao.getBackground();
            public void mouseEntered(MouseEvent evt) {
                botao.setBackground(originalColor.brighter());
            }
            public void mouseExited(MouseEvent evt) {
                botao.setBackground(originalColor);
            }
        });

        return botao;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String comando = e.getActionCommand();

        if ("0123456789.".contains(comando)) {
            handleNumberInput(comando);
        } else if ("/*-+".contains(comando)) {
            handleOperatorInput(comando);
        } else if ("=".equals(comando)) {
            handleEquals();
        } else if ("C".equals(comando)) {
            handleClearAll();
        } else if ("CE".equals(comando)) {
            handleClearEntry();
        }
    }

    private void handleNumberInput(String digito) {
        if (novaEntrada) {
            visor.setText("");
            novaEntrada = false;
        }
        if (digito.equals(".") && visor.getText().contains(".")) {
            return;
        }
        visor.setText(visor.getText() + digito);
    }

    private void handleOperatorInput(String op) {
        if (!operador.isEmpty() && !novaEntrada) {
            handleEquals();
        }
        
        try {
            num1 = Double.parseDouble(visor.getText());
            operador = op;
            novaEntrada = true;
        } catch (NumberFormatException ex) {
            visor.setText("Erro");
            novaEntrada = true;
        }
    }
    
    private void handleEquals() {
        if (operador.isEmpty()) {
            return;
        }
        
        try {
            double num2 = Double.parseDouble(visor.getText());
            double resultado = 0;

            switch (operador) {
                case "+": resultado = num1 + num2; break;
                case "-": resultado = num1 - num2; break;
                case "*": resultado = num1 * num2; break;
                case "/":
                    if (num2 == 0) {
                        visor.setText("Erro de Divisão");
                        novaEntrada = true;
                        operador = "";
                        return;
                    }
                    resultado = num1 / num2;
                    break;
            }

            if (resultado == (long) resultado) {
                visor.setText(String.format("%d", (long) resultado));
            } else {
                visor.setText(String.format("%s", resultado));
            }

            num1 = resultado;
            novaEntrada = true;
            operador = "";

        } catch (NumberFormatException ex) {
            visor.setText("Erro");
            novaEntrada = true;
        }
    }

    private void handleClearAll() {
        visor.setText("0");
        num1 = 0;
        operador = "";
        novaEntrada = true;
    }

    private void handleClearEntry() {
        visor.setText("0");
        novaEntrada = true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CalculadoraSwing().setVisible(true);
        });
    }
}
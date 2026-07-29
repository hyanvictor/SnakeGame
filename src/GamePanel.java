import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Random;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements ActionListener {

	final static int SCREEN_WIDTH = 600; // Largura da tela
	final static int SCREEN_HEIGHT = 600; // Altura da tela
	final static int UNITY_SIZE = 25; // tamanho das unidades dentro do jogo
	final static int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / UNITY_SIZE; // quantidade de unidades que cabem dentro do jogo (14.400)
	final static int DELAY = 33; // essa variável define o FPS do jogo. o delay esta em ms (milisegundos), delay = 1000/16 = 60 FPS.
	final int x[] = new int[GAME_UNITS]; // esse array armazena as cod. do corpo da cobra no eixo X. (o tamanho do array é 14.400, oque significa que temos 14.400 pixels de coordenadas possíveis no eixo X)
	final int y[] = new int[GAME_UNITS]; // esse armazena as cod. do corpo da cobra no eixo Y. (o tamanho do array é 14.400, oque significa que temos 14.400 pixels de coordenadas possíveis no eixo Y)
	int bodyParts = 2; // quantidade de partes que a cobra inicia o jogo
	int applesEaten; // armazena a quantidade de maças comidas
	int appleX; // essa variável armazena as coordenadas da maça no eixo X
	int appleY; // essa variável armazena as coordenadas da maça no eixo Y
	char direction = 'R'; // essa variável define a direção que a cobra inicia se movendo, ou seja direita (R é de RIGHT, RIGHT = direita).
	boolean running = false; // variável que define se o jogo esta rodando ou não, por padrão é falso, oque significa que só ao apertar o botão de inciar o programa que ele vira true.
	Timer timer; // essa classe/variável é a responsável por agendar as tarefas de desenhar o jogo, e executa-las em ordem, criando asism o movimento do jogo, utilizando o DELAY como parametro de tempo para desenhar a tela (o FPS).
	Random random; // essa classe/variável, é a responsável por criar coordenadas aleatórias para a maça. 

	GamePanel() {
		// tela do jogo.
		random = new Random();
		this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
		this.setBackground(Color.BLACK);
		this.setFocusable(true);
		this.addKeyListener(new MyKeyAdapter());
		startGame();
	}

	public void startGame() {
		newApple();
		running = true;
		timer = new Timer(DELAY, this);
		timer.start();
	}

	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		draw(g);
	}

	public void draw(Graphics g) {
		if (running) {
		// sempre que running = true; o Timer vai chamar tudo isso e renderizar.
			// Maça
			g.setColor(Color.red);
			g.fillOval(appleX, appleY, UNITY_SIZE, UNITY_SIZE);

			// Cobra
			for (int i = 0; i < bodyParts; i++) {
				if (i == 0) {
					g.setColor(Color.green);
					g.fillRect(x[i], y[i], UNITY_SIZE, UNITY_SIZE);
				} else {
					g.setColor(new Color(45, 180, 0));
					g.fillRect(x[i], y[i], UNITY_SIZE, UNITY_SIZE);
				}
			}
			g.setColor(Color.blue);
			g.setFont(new Font("Ink free",Font.BOLD, 30));
			FontMetrics metrics = getFontMetrics(g.getFont());
			g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics.stringWidth("Score: " + applesEaten))/2, g.getFont().getSize());
		} else {
			// aqui o running ta como false, então eu passo a função gamerOver.
			gameOver(g);
		}

	}

	public void newApple() {
		appleX = random.nextInt((int) (SCREEN_WIDTH / UNITY_SIZE)) * UNITY_SIZE;
		appleY = random.nextInt((int) (SCREEN_HEIGHT / UNITY_SIZE)) * UNITY_SIZE;
	}

	public void move() {
		for (int i = bodyParts; i > 0; i--) {
			x[i] = x[i - 1];
			y[i] = y[i - 1];
		}

		switch (direction) {
		case 'U':
			y[0] = y[0] - UNITY_SIZE;
			break;
		case 'D':
			y[0] = y[0] + UNITY_SIZE;
			break;
		case 'L':
			x[0] = x[0] - UNITY_SIZE;
			break;
		case 'R':
			x[0] = x[0] + UNITY_SIZE;
			break;
		}
	}

	public void checkApple() {
		if((x[0] == appleX) && (y[0] == appleY)) {
			bodyParts++;
			applesEaten++;
			newApple();
		}
	}

	public void checkCollisions() {
		// checa se a cabeca bateu no corpo
			// um for para percorrer os dois arrays que tem as coordenadas das partes do corpo da cobra.
				// "i = tamanho do corpo da cobra; enquanto i for maior que 0; i--" enquanto i for maior que zero, ele vai contar menor 1, então se a cobra tem 10 partes, o i decrementa até chegar no 0, por que 0 > 0? não, então ele para o loop.
					// o if vai checar se, a coordenada da cabeça (posição 0 do array), for igual a qualquer outra coordenada dentro do array x ele para o jogo, o mesmo para o Y.
		for (int i = bodyParts; i > 0; i--) {
			if ((x[0] == x[i]) && (y[0] == y[i])) {
				running = false;
			}
			
			if (x[0] < 0) {
				running = false;
			}

			if (x[0] > SCREEN_WIDTH) {
				running = false;
			}

			if (y[0] < 0) {
				running = false;
			}

			if (y[0] > SCREEN_HEIGHT) {
				running = false;
			}
			
			// para o timer sempre que o jogo NÃO estiver rodando, ou seja, sempre que running = false; o timer para, e tudo para de ser renderizado.
			if (!running) {
				timer.stop();
			}
		}
	}

	public void gameOver(Graphics g) {
		// Texto do "Gamer Over". quando o jogo acaba (running = false) essa tela aparece.
		
		g.setColor(Color.red);
		g.setFont(new Font("Ink free",Font.BOLD, 75));
		FontMetrics metrics = getFontMetrics(g.getFont());
		g.drawString("Game Over", (SCREEN_WIDTH - metrics.stringWidth("Game Over"))/2, SCREEN_HEIGHT/2);
		
		// Junto com a tela de game over, coloquei os pontos, então sempre que o jogo acaba, voce visualiza os seus pontos feitos.
		
		g.setColor(Color.red);
		g.setFont(new Font("Ink free",Font.BOLD, 30));
		FontMetrics metrics2 = getFontMetrics(g.getFont());
		g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics2.stringWidth("Score: " + applesEaten))/2, g.getFont().getSize());
	}

	@Override
	public void actionPerformed(ActionEvent e) {

		if (running) {
			move();
			checkApple();
			checkCollisions();
		}
		repaint();
	}

	public class MyKeyAdapter extends KeyAdapter {
		// classe que mapea as teclas do teclado para movimento dentro do jogo.
		@Override
		public void keyPressed(KeyEvent e) {
			// tudo dentro de um switch, pois quero que essa lógica rode junto com o jogo ate que ele acabe (runnning = false).
			switch (e.getKeyCode()) {
			// se a direção for diferente de R, então eu posso mudar para L, ou seja, se eu estiver indo para baixo, ou para cima, eu posso ir para a direita, mas se eu ja estiver indo para a direita, pq eu vou permitir que o usuário clique para a direita e a direção mude?
			case KeyEvent.VK_LEFT:
				if (direction != 'R') {
					direction = 'L';
				}
				break;
			// mesma lógica explicada acima.
			case KeyEvent.VK_RIGHT:
				if (direction != 'L') {
					direction = 'R';
				}
				break;
			case KeyEvent.VK_UP:
				if (direction != 'D') {
					direction = 'U';
				}
				break;
			case KeyEvent.VK_DOWN:
				if (direction != 'U') {
					direction = 'D';
				}
				break;
			}
		}
	}
}

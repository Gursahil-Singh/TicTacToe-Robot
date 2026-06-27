public class BestMove {
	private String[][] board;
	private String player;
	private String opponent;
	private String winner;
	private boolean playerGoesFirst = false;
	private boolean isGameOver = false;

	public BestMove(String[][] board, String playerSymbol, boolean playerGoesFirst) {
		this.board = board;
		this.player = playerSymbol;
		this.playerGoesFirst = playerGoesFirst;

		if(playerSymbol.equals("o")) {
			this.opponent = "x";
		} else {
			this.opponent = "o";
		}
	}

	public void setBoard(String[][] board) {
		this.board = board;
	}

	public boolean isGameOver() {
		return this.isGameOver;
	}

	public String getWinner() {
		if (!this.isGameOver) {
			return ("The game isn't over yet!");
		}

		return this.winner;
	}

	public boolean isPlayerFirst() {
		return this.playerGoesFirst;
	}

	public String getSymbol(String player) {
		if (player.equals("player")) {
			return this.player;
		} else {
			return this.opponent;
		}
	}

	public String[][] getBoard() {
		return this.board;
	}

	public boolean checkProgress(String[][] board, String playerSymbol) {
		//Checking rows for two-in-a-row
		for (int i = 0; i < 3; i++) {
			if (board[i][0].equals(board[i][1]) || board[i][1].equals(board[i][2])) {
				return(board[i][1].equals(playerSymbol));
			}
		}
		//Checking columns for two-in-a-row
		for (int i = 0; i < 3; i++) {
			if (board[0][i].equals(board[1][i]) || board[1][i].equals(board[2][i])) {
				return(board[1][i].equals(playerSymbol));
			}
		}

		//Checking diagonals for two-in-a-row
		if (board[0][0].equals(board[1][1]) || board[1][1].equals(board[2][2])) {
			return(board[1][1].equals(playerSymbol));
		}

		if (board[2][0].equals(board[1][1]) || board[1][1].equals(board[0][2])) {
			return(board[1][1].equals(playerSymbol));
		}

		return false;
	}

	public int checkForWin(String[][] board) {
		//Checking rows for win
		for (int i = 0; i < 3; i++) {
			if (board[i][0].equals(board[i][1]) && board[i][1].equals(board[i][2])) {
				if (board[i][0].equals(opponent)) {
					return 10;
				} else if (board[i][0].equals(player)) {
					return -10;
				}
			}
		}
		//Checking columns for win
		for (int i = 0; i < 3; i++) {
			if (board[0][i].equals(board[1][i]) && board[1][i].equals(board[2][i])) {
				if (board[0][i].equals(opponent)) {
					return 10;
				} else if (board[0][i].equals(player)) {
					return -10;
				}
			}
		}
		//Checking diagonals for win
		if (board[0][0].equals(board[1][1]) && board[1][1].equals(board[2][2])) {
			if (board[0][0].equals(opponent)) {
				return 10;
			} else if (board[0][0].equals(player)) {
				return -10;
			}
		}

		if (board[2][0].equals(board[1][1]) && board[1][1].equals(board[0][2])) {
			if (board[2][0].equals(opponent)) {
				return 10;
			} else if (board[2][0].equals(player)) {
				return -10;
			}
		}

		return 0;
	}

	public int minimax(String[][] board, int depth, boolean isMaximizingPlayer) {
		int score = checkForWin(board);

		//If either maximizer or minimizer have won the game, return the score
		if (score == 10) {
			return score - depth;
		}

		if (score == -10) {
			return score + depth;
		}

		//At this point, there is no winner since the previous if condition was never met. If the board has no more moves left, return 0
		if (isGameOver(board)) {
			return 0;
		}

		if (isMaximizingPlayer) {
			int best = -1000;

			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					//If cell is empty, make a move
					if (board[i][j].equals("")) {
						board[i][j] = player;

						//Recursively calculate the best move
						best = Math.max(best, minimax(board, depth+1, !isMaximizingPlayer));

						//Undo the move
						board[i][j] = "";
					}
				}
			}
			return best;
		} else {
			int best = 1000;

			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					//If cell is empty, make a move
					if (board[i][j].equals("")) {
						board[i][j] = player;

						//Recursively calculate the best move for the opponent
						best = Math.min(best, minimax(board, depth+1, !isMaximizingPlayer));

						//Undo the move
						board[i][j] = "";
					}
				}
			}
			return best;
		}
	}

	public boolean isGameOver(String[][] board) {
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				if (board[i][j].equals("")) {
					return false;
				}
			}
		}
		return true;
	}

	public void updateWinStatus() {
		if (checkForWin(this.board) != 0 || isGameOver(this.board)) {
			if (checkForWin(this.board) == 10) {
				this.winner = opponent;
			} else if (checkForWin(this.board) == -10) {
				this.winner = player;
			} else {
				this.winner = "draw";
			}

			this.isGameOver = true;
		}
	}

	public int[] findBestMove() {
		int best = -1000;
		int[] bestMove = new int[2];

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				if (board[i][j].equals("")) {
					board[i][j] = opponent;

					int move = minimax(board, 0, false);

					board[i][j] = "";

					if (move > best) {
						bestMove[0] = i;
						bestMove[1] = j;
						best = move;
					}
				}
			}
		}

		this.board[bestMove[0]][bestMove[1]] = opponent;

		updateWinStatus();

		return bestMove;
	}
}
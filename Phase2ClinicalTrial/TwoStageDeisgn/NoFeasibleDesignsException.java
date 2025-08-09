package TwoStageDeisgn;

public class NoFeasibleDesignsException extends Exception{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public NoFeasibleDesignsException() {
		super("There is no feasible design! Try larger maximal sample limit.");
	}
}
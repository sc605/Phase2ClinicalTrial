package TwoStageDeisgn;

public class BinomialDesign extends TwoStageDesign{
	public BinomialDesign(double alpha, double beta, double px, double py, int minN, BinomialFixedN[] designs)
			throws NoFeasibleDesignsException {
		super(alpha, beta, px, py, minN, designs);
	}
//	public BinomialDesign(double alpha, double beta, double px, double py, int N) throws NoFeasibleDesignsException{
//		super(alpha, beta, px, py, 10, designs(alpha, beta, px, py, N));
//	}
//	private static TwoStageFixedN[] designs(double alpha, double beta, double px, double py, int N) {
//		int minN = 10;
//		TwoStageFixedN[] designs = new BinomialFixedN[N-minN+1];
//		for(int n = minN; n<=N; n++) {
//			designs[n-minN] = new BinomialFixedN(alpha, beta, px, py, n);
//			System.out.println(designs[n-minN].print());
//		}
//		return designs;
//	}
//	public static void main(String[] args) throws NoFeasibleDesignsException {
//		long startTime = System.nanoTime();
//		BinomialDesign s = new BinomialDesign(0.15, 0.2, 0.5, 0.3, 60);
//		long endTime = System.nanoTime();
//		long totalTime = endTime - startTime;
//		System.out.format("Running time: %6.2fs\n", totalTime / 1000000000.0);
//		System.out.println(s.printMinimax());
//		System.out.println(s.printOptimal());
//	}
}

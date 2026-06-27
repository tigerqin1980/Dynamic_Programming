/**
 * 运筹学——动态规划
 * 问题1：投资问题（Investment Problem）
 *
 * 【问题描述】
 *   共有 10 单位资金，可分配给 8 个投资机会。
 *   对机会 i 投入 j 单位资金，可获得收益 returns[i][j]。
 *   所有机会决策结束后，剩余每单位资金可获得 0.5 的残值收益。
 *   目标：最大化总收益。
 *
 * 【DP 建模】
 *   阶段 i    ：第 i 个投资机会（i = 7 → 0，逆序回推）
 *   状态 s    ：当前可用资金量（0 ~ 10）
 *   决策 d    ：对机会 i 投入 d 单位资金（0 ≤ d ≤ min(s, 4)）
 *   递推方程  ：f[i][s] = max{ returns[i][d] + f[i+1][s-d] }
 *   终止条件  ：f[8][s] = s × 0.5
 */
class InvestmentProblem {

    // -----------------------------------------------------------------------
    // 问题参数
    // -----------------------------------------------------------------------

    /** 总资金单位数 */
    static final int BUDGET = 10;

    /** 投资机会数量 */
    static final int N = 8;

    /** 每个机会最多可投入的资金量 */
    static final int MAX_INVEST = 4;

    /** 剩余资金的单位残值收益率 */
    static final double RESIDUAL_RATE = 0.5;

    /**
     * 收益表 returns[i][j]：
     *   机会 i（0-indexed，对应 PPT 中机会 1~8）投入 j 单位时的收益。
     *   数据来源：PPT 原题。
     */
    static final double[][] returns = {
            // j=0   j=1   j=2   j=3   j=4
            { 0.0,  4.1,  5.8,  6.5,  6.8 },  // 机会 1
            { 0.0,  1.8,  3.0,  3.9,  4.5 },  // 机会 2
            { 0.0,  1.5,  2.5,  3.3,  3.8 },  // 机会 3
            { 0.0,  2.2,  3.8,  4.8,  5.5 },  // 机会 4
            { 0.0,  1.3,  2.4,  3.2,  3.9 },  // 机会 5
            { 0.0,  4.2,  5.9,  6.6,  6.8 },  // 机会 6
            { 0.0,  2.2,  3.5,  4.2,  4.6 },  // 机会 7
            { 0.0,  1.0,  1.7,  2.3,  2.8 },  // 机会 8
    };

    // -----------------------------------------------------------------------
    // DP 表（全局，供各步骤共用）
    // -----------------------------------------------------------------------

    /**
     * f[i][s]：在阶段 i、手持 s 单位资金时，
     * 从机会 i 到机会 8（含剩余残值）所能获得的最大累计收益。
     * f[N][s] 一行存放终止条件（纯残值）。
     */
    static double[][] f = new double[N + 1][BUDGET + 1];

    /**
     * bestD[i][s]：状态 (i, s) 下对机会 i 的最优投入量。
     * 用于最后回溯还原完整方案。
     */
    static int[][] bestD = new int[N][BUDGET + 1];

    // -----------------------------------------------------------------------
    // 主方法：依次执行四个步骤
    // -----------------------------------------------------------------------
    public static void main(String[] args) {
        printHeader();
        step1_setTerminalCondition();
        step2_backwardInduction();
        step3_printOptimalValue();
        step4_backtrack();
    }

    // -----------------------------------------------------------------------
    // 打印标题
    // -----------------------------------------------------------------------
    static void printHeader() {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║     运筹学·动态规划 —— 投资问题 Investment Problem    ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.printf("  总资金：%d 单位  |  投资机会：%d 个  |  "
                        + "每机会上限：%d 单位  |  残值率：%.1f%n%n",
                BUDGET, N, MAX_INVEST, RESIDUAL_RATE);
    }

    // -----------------------------------------------------------------------
    // 第一步：设置终止条件
    // -----------------------------------------------------------------------
    /**
     * 所有机会决策完毕后（阶段越界 i=8），
     * 剩余 s 单位资金的收益 = s × RESIDUAL_RATE。
     * 这是后向递推的"起始基准"。
     */
    static void step1_setTerminalCondition() {
        System.out.println("【第一步】设置终止条件：f[8][s] = s × 0.5");
        System.out.printf("  %-8s", "s =");
        for (int s = 0; s <= BUDGET; s++) System.out.printf("%6d", s);
        System.out.printf("%n  %-8s", "f[8][s] =");
        for (int s = 0; s <= BUDGET; s++) {
            f[N][s] = s * RESIDUAL_RATE;
            System.out.printf("%6.1f", f[N][s]);
        }
        System.out.println("\n");
    }

    // -----------------------------------------------------------------------
    // 第二步：后向递推
    // -----------------------------------------------------------------------
    /**
     * 核心 DP 递推，从阶段 i=7（机会8）逐步回推到阶段 i=0（机会1）。
     *
     * 对每个 (i, s) 组合，枚举决策 d：
     *   - 总收益 = returns[i][d]（本阶段）+ f[i+1][s-d]（后续最优）
     *   - 取最大值存入 f[i][s]，记录最优决策 bestD[i][s]
     */
    /** 返回由 n 个 '-' 组成的字符串，兼容 Java 8 */
    static String dashes(int n) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < n; k++) sb.append('-');
        return sb.toString();
    }

    static void step2_backwardInduction() {
        System.out.println("【第二步】后向递推（机会 8 → 机会 1）");

        for (int i = N - 1; i >= 0; i--) {
            System.out.printf("%n  -- 阶段 i=%d（机会 %d）"
                            + "  f[%d][s] = max{ r[%d][d] + f[%d][s-d] } --%n",
                    i, i + 1, i, i, i + 1);
            System.out.printf("  %-5s %-8s %-12s %-16s %-10s%n",
                    "s", "最优 d*", "r[i][d*]", "f[i+1][s-d*]", "f[i][s]");
            System.out.println("  " + dashes(56));

            for (int s = 0; s <= BUDGET; s++) {
                double maxVal = Double.NEGATIVE_INFINITY;
                int    optD   = 0;

                // 枚举所有合法投入量 d（不超过持有量，不超过每机会上限）
                for (int d = 0; d <= Math.min(s, MAX_INVEST); d++) {
                    double val = returns[i][d] + f[i + 1][s - d];
                    if (val > maxVal) {
                        maxVal = val;
                        optD   = d;
                    }
                }

                f[i][s]     = maxVal;  // 存储该状态最优收益
                bestD[i][s] = optD;    // 存储该状态最优决策

                System.out.printf("  %-5d %-8d %-12.1f %-16.1f %-10.1f%n",
                        s, optD, returns[i][optD],
                        f[i + 1][s - optD], f[i][s]);
            }
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第三步：输出最优总收益
    // -----------------------------------------------------------------------
    /**
     * f[0][BUDGET] 即为：从机会 1 出发、持有全部 10 单位资金时的最大总收益。
     */
    static void step3_printOptimalValue() {
        System.out.println("【第三步】最优总收益");
        System.out.printf("  f[0][%d] = %.2f%n%n", BUDGET, f[0][BUDGET]);
    }

    // -----------------------------------------------------------------------
    // 第四步：回溯还原最优方案
    // -----------------------------------------------------------------------
    /**
     * 从状态 (0, BUDGET) 出发，依据 bestD 逐阶段还原最优投入量。
     *   1. d* = bestD[i][rem]           → 本阶段最优投入量
     *   2. 累加 returns[i][d*]          → 本阶段收益
     *   3. rem -= d*                    → 更新剩余资金，进入下一阶段
     * 最终剩余资金按残值率计入总收益。
     */
    static void step4_backtrack() {
        System.out.println("【第四步】回溯还原最优投资方案");
        System.out.printf("  %-8s %-10s %-10s %-10s%n",
                "投资机会", "投入资金", "获得收益", "剩余资金");
        System.out.println("  " + dashes(42));

        int    rem   = BUDGET;   // 当前剩余资金
        double total = 0.0;      // 累计总收益

        for (int i = 0; i < N; i++) {
            int    d      = bestD[i][rem];   // 查表得最优投入量
            double profit = returns[i][d];   // 本阶段收益
            rem    -= d;
            total  += profit;
            System.out.printf("  机会 %-3d  %-10d %-10.1f %-10d%n",
                    i + 1, d, profit, rem);
        }

        // 剩余资金的残值收益
        double residual = rem * RESIDUAL_RATE;
        total += residual;
        System.out.println("  " + dashes(42));
        System.out.printf("  剩余 %d 单位 × %.1f（残值率）= %.1f%n",
                rem, RESIDUAL_RATE, residual);
        System.out.println();
        System.out.printf("  最优总收益 = %.2f%n", total);
        System.out.println("======================================================");
    }
}

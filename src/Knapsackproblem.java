/**
 * 运筹学——动态规划
 * 问题3：背包问题（Knapsack Problem）
 *
 * 【问题描述】
 *   有一个容量为 10 磅的背包，可放入 3 种物品（每种数量不限）。
 *   每种物品有固定的重量和收益（每件）。
 *   目标：在不超过背包容量的前提下，最大化装入物品的总收益。
 *
 * 【DP 建模】
 *   阶段 i    ：第 i 种物品（i = 2 → 0，逆序回推）
 *   状态 d    ：当前背包剩余容量（0 ~ 10 磅）
 *   决策 x    ：装入第 i 种物品 x 件（0 ≤ x，且 x × weight[i] ≤ d）
 *   递推方程  ：f[i][d] = max{ x×profit[i] + f[i+1][d - x×weight[i]] }
 *   终止条件  ：f[3][d] = 0（所有物品决策完毕，无剩余收益）
 */
class KnapsackProblem {

    // -----------------------------------------------------------------------
    // 问题参数
    // -----------------------------------------------------------------------

    /** 背包总容量（磅） */
    static final int CAPACITY = 10;

    /** 物品种类数 */
    static final int N = 3;

    /**
     * 每件物品的单位收益。
     * profit[i]：第 i 种物品（0-indexed）每件的收益。
     * 数据来源：PPT 原题。
     *   物品1：收益 11，重量 4 磅
     *   物品2：收益  7，重量 3 磅
     *   物品3：收益 12，重量 5 磅
     */
    static final int[] profit = { 11, 7, 12 };

    /**
     * 每件物品的重量（磅）。
     * weight[i]：第 i 种物品（0-indexed）每件的重量。
     */
    static final int[] weight = { 4, 3, 5 };

    // -----------------------------------------------------------------------
    // DP 表
    // -----------------------------------------------------------------------

    /**
     * f[i][d]：在阶段 i、背包剩余容量为 d 磅时，
     * 从第 i 种物品到第 3 种物品所能获得的最大总收益。
     * f[N][d] 行存放终止条件（全为 0）。
     */
    static double[][] f = new double[N + 1][CAPACITY + 1];

    /**
     * bestX[i][d]：状态 (i, d) 下第 i 种物品的最优装入件数。
     * 用于最后回溯还原完整方案。
     */
    static int[][] bestX = new int[N][CAPACITY + 1];

    // -----------------------------------------------------------------------
    // 主方法
    // -----------------------------------------------------------------------
    public static void main(String[] args) {
        printHeader();
        step1_setTerminalCondition();
        step2_backwardInduction();
        step3_printOptimalValue();
        step4_backtrack();
    }

    // -----------------------------------------------------------------------
    // 辅助：生成分隔线（兼容 Java 8，不使用 String.repeat）
    // -----------------------------------------------------------------------
    static String dashes(int n) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < n; k++) sb.append('-');
        return sb.toString();
    }

    // -----------------------------------------------------------------------
    // 打印标题
    // -----------------------------------------------------------------------
    static void printHeader() {
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║      运筹学·动态规划 —— 背包问题 Knapsack Problem      ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.printf("  背包容量：%d 磅  |  物品种类：%d 种%n", CAPACITY, N);
        System.out.println("  物品信息：");
        System.out.printf("  %-8s %-10s %-10s%n", "物品", "单件收益", "单件重量(磅)");
        System.out.println("  " + dashes(32));
        for (int i = 0; i < N; i++) {
            System.out.printf("  物品 %-3d  %-10d %-10d%n", i + 1, profit[i], weight[i]);
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第一步：设置终止条件
    // -----------------------------------------------------------------------
    /**
     * 所有物品决策完毕后（阶段越界 i=3），
     * 无论剩余多少容量，收益均为 0。
     * 这是后向递推的"起始基准"。
     */
    static void step1_setTerminalCondition() {
        System.out.println("【第一步】设置终止条件：f[3][d] = 0（背包无法再产生收益）");
        System.out.printf("  %-10s", "d =");
        for (int d = 0; d <= CAPACITY; d++) System.out.printf("%6d", d);
        System.out.printf("%n  %-10s", "f[3][d] =");
        for (int d = 0; d <= CAPACITY; d++) {
            f[N][d] = 0.0;  // 终止条件
            System.out.printf("%6.1f", f[N][d]);
        }
        System.out.println("\n");
    }

    // -----------------------------------------------------------------------
    // 第二步：后向递推
    // -----------------------------------------------------------------------
    /**
     * 核心 DP 递推，从阶段 i=2（物品3）逐步回推到阶段 i=0（物品1）。
     *
     * 对每个 (i, d) 组合，枚举决策 x（装入第 i 种物品的件数）：
     *   - 合法范围  ：x ≥ 0 且 x × weight[i] ≤ d（不超过剩余容量）
     *   - 本阶段收益 = x × profit[i]
     *   - 后续最优  = f[i+1][d - x×weight[i]]
     *   - 取最大值存入 f[i][d]，记录最优决策 bestX[i][d]
     */
    static void step2_backwardInduction() {
        System.out.println("【第二步】后向递推（物品 3 → 物品 1）");

        for (int i = N - 1; i >= 0; i--) {
            System.out.printf("%n  -- 阶段 i=%d（物品 %d，收益=%d/件，重量=%d磅/件）"
                            + "  f[%d][d] = max{ x×%d + f[%d][d-x×%d] } --%n",
                    i, i + 1, profit[i], weight[i], i, profit[i], i + 1, weight[i]);
            System.out.printf("  %-5s %-8s %-12s %-16s %-10s%n",
                    "d", "最优 x*", "x*×profit", "f[i+1][d-x*×w]", "f[i][d]");
            System.out.println("  " + dashes(56));

            for (int d = 0; d <= CAPACITY; d++) {
                double maxVal = Double.NEGATIVE_INFINITY;
                int    optX   = 0;

                // 枚举装入件数 x：每件占 weight[i] 磅，不超过剩余容量 d
                for (int x = 0; x * weight[i] <= d; x++) {
                    double val = x * profit[i] + f[i + 1][d - x * weight[i]];
                    if (val > maxVal) {
                        maxVal = val;
                        optX   = x;
                    }
                }

                f[i][d]     = maxVal;  // 存储该状态最优收益
                bestX[i][d] = optX;    // 存储该状态最优决策

                System.out.printf("  %-5d %-8d %-12.1f %-16.1f %-10.1f%n",
                        d, optX, (double) optX * profit[i],
                        f[i + 1][d - optX * weight[i]], f[i][d]);
            }
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第三步：输出最优总收益
    // -----------------------------------------------------------------------
    /**
     * f[0][CAPACITY] 即为：从物品1开始、背包容量为 10 磅时的最大总收益。
     */
    static void step3_printOptimalValue() {
        System.out.println("【第三步】最优总收益");
        System.out.printf("  f[0][%d] = %.2f%n%n", CAPACITY, f[0][CAPACITY]);
    }

    // -----------------------------------------------------------------------
    // 第四步：回溯还原最优方案
    // -----------------------------------------------------------------------
    /**
     * 从状态 (0, CAPACITY) 出发，依据 bestX 逐阶段还原最优装入件数。
     *   1. x* = bestX[i][rem]              → 本阶段最优装入件数
     *   2. 累加 x* × profit[i]             → 本阶段收益
     *   3. rem -= x* × weight[i]           → 更新剩余容量，进入下一阶段
     */
    static void step4_backtrack() {
        System.out.println("【第四步】回溯还原最优装包方案");
        System.out.printf("  %-8s %-10s %-12s %-12s %-10s%n",
                "物品", "装入件数", "占用重量(磅)", "获得收益", "剩余容量(磅)");
        System.out.println("  " + dashes(56));

        int    rem   = CAPACITY;  // 当前背包剩余容量
        double total = 0.0;       // 累计总收益

        for (int i = 0; i < N; i++) {
            int    x       = bestX[i][rem];       // 查表得最优装入件数
            int    usedW   = x * weight[i];       // 本阶段占用重量
            double earned  = x * profit[i];       // 本阶段收益
            rem   -= usedW;
            total += earned;
            System.out.printf("  物品 %-3d  %-10d %-14d %-12.1f %-10d%n",
                    i + 1, x, usedW, earned, rem);
        }

        System.out.println("  " + dashes(56));
        System.out.printf("  剩余容量：%d 磅（未使用）%n", rem);
        System.out.println();
        System.out.printf("  最优总收益 = %.2f%n", total);
        System.out.println("=======================================================");
    }
}
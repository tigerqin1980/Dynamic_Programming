/**
 * 运筹学——动态规划
 * 问题2：资源分配问题（Resource Allocation Problem）
 *
 * 【问题描述】
 *   Finco 公司有 6000 美元（6 单位，每单位 1000 美元）可用于 3 个投资项目。
 *   对项目 i 投入 x 单位资金，可获得净现值（NPV）r[i][x]。
 *   每个项目的投入必须是 1000 美元的整数倍（即整数单位）。
 *   目标：最大化总 NPV。
 *
 * 【DP 建模】
 *   阶段 i    ：第 i 个投资项目（i = 2 → 0，逆序回推）
 *   状态 s    ：当前可用资金量（0 ~ 6 单位）
 *   决策 x    ：对项目 i 投入 x 单位资金（0 ≤ x ≤ s）
 *   递推方程  ：f[i][s] = max{ r[i][x] + f[i+1][s-x] }，0 ≤ x ≤ s
 *   终止条件  ：f[3][s] = 0（所有项目决策完毕，无残值）
 */
class ResourceAllocation {

    // -----------------------------------------------------------------------
    // 问题参数
    // -----------------------------------------------------------------------

    /** 总资金单位数（6 × $1000 = $6000） */
    static final int BUDGET = 6;

    /** 投资项目数量 */
    static final int N = 3;

    /**
     * NPV 收益表 r[i][x]：
     *   项目 i（0-indexed，对应 PPT 中项目 1~3）投入 x 单位时的净现值（千美元）。
     *   数据来源：PPT 原题。
     *
     *        x=0  x=1  x=2  x=3  x=4  x=5  x=6
     *   项目1:  0    2    5    6    8    9    9
     *   项目2:  0    1    3    5    6    7    7
     *   项目3:  0    3    4    4    5    6    6
     */
    static final double[][] r = {
            // x=0  x=1  x=2  x=3  x=4  x=5  x=6
            { 0.0,  2.0,  5.0,  6.0,  8.0,  9.0,  9.0 },  // 项目 1
            { 0.0,  1.0,  3.0,  5.0,  6.0,  7.0,  7.0 },  // 项目 2
            { 0.0,  3.0,  4.0,  4.0,  5.0,  6.0,  6.0 },  // 项目 3
    };

    // -----------------------------------------------------------------------
    // DP 表
    // -----------------------------------------------------------------------

    /**
     * f[i][s]：在阶段 i、可用资金为 s 单位时，
     * 从项目 i 到项目 3 所能获得的最大总 NPV。
     * f[N][s] 行存放终止条件（全为 0）。
     */
    static double[][] f = new double[N + 1][BUDGET + 1];

    /**
     * bestX[i][s]：状态 (i, s) 下对项目 i 的最优投入量。
     * 用于最后回溯还原完整方案。
     */
    static int[][] bestX = new int[N][BUDGET + 1];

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
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║   运筹学·动态规划 —— 资源分配问题 Resource Allocation     ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.printf("  总资金：%d 单位（每单位$1000）  |  投资项目：%d 个%n%n",
                BUDGET, N);
    }

    // -----------------------------------------------------------------------
    // 第一步：设置终止条件
    // -----------------------------------------------------------------------
    /**
     * 三个项目全部决策完毕后（阶段越界 i=3），
     * 无论剩余多少资金，NPV 均为 0（本题无残值）。
     * 这是后向递推的"起始基准"。
     */
    static void step1_setTerminalCondition() {
        System.out.println("【第一步】设置终止条件：f[3][s] = 0（无残值）");
        System.out.printf("  %-10s", "s =");
        for (int s = 0; s <= BUDGET; s++) System.out.printf("%6d", s);
        System.out.printf("%n  %-10s", "f[3][s] =");
        for (int s = 0; s <= BUDGET; s++) {
            f[N][s] = 0.0;   // 终止条件：所有项目决策完毕，NPV = 0
            System.out.printf("%6.1f", f[N][s]);
        }
        System.out.println("\n");
    }

    // -----------------------------------------------------------------------
    // 第二步：后向递推
    // -----------------------------------------------------------------------
    /**
     * 核心 DP 递推，从阶段 i=2（项目3）逐步回推到阶段 i=0（项目1）。
     *
     * 对每个 (i, s) 组合，枚举决策 x（投入项目 i 的资金量）：
     *   - 合法范围  ：0 ≤ x ≤ s（不超过当前持有资金）
     *   - 本阶段NPV = r[i][x]
     *   - 后续最优  = f[i+1][s-x]
     *   - 取最大值存入 f[i][s]，记录最优决策 bestX[i][s]
     */
    static void step2_backwardInduction() {
        System.out.println("【第二步】后向递推（项目 3 → 项目 1）");

        for (int i = N - 1; i >= 0; i--) {
            System.out.printf("%n  -- 阶段 i=%d（项目 %d）"
                            + "  f[%d][s] = max{ r[%d][x] + f[%d][s-x] } --%n",
                    i, i + 1, i, i, i + 1);
            System.out.printf("  %-5s %-8s %-12s %-16s %-10s%n",
                    "s", "最优 x*", "r[i][x*]", "f[i+1][s-x*]", "f[i][s]");
            System.out.println("  " + dashes(56));

            for (int s = 0; s <= BUDGET; s++) {
                double maxVal = Double.NEGATIVE_INFINITY;
                int    optX   = 0;

                // 枚举所有合法投入量 x（不超过当前可用资金）
                for (int x = 0; x <= s; x++) {
                    double val = r[i][x] + f[i + 1][s - x];
                    if (val > maxVal) {
                        maxVal = val;
                        optX   = x;
                    }
                }

                f[i][s]     = maxVal;  // 存储该状态最优 NPV
                bestX[i][s] = optX;    // 存储该状态最优决策

                System.out.printf("  %-5d %-8d %-12.1f %-16.1f %-10.1f%n",
                        s, optX, r[i][optX],
                        f[i + 1][s - optX], f[i][s]);
            }
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第三步：输出最优总 NPV
    // -----------------------------------------------------------------------
    /**
     * f[0][BUDGET] 即为：从项目 1 出发、持有全部 6 单位资金时的最大总 NPV。
     */
    static void step3_printOptimalValue() {
        System.out.println("【第三步】最优总 NPV");
        System.out.printf("  f[0][%d] = %.2f（千美元）%n%n", BUDGET, f[0][BUDGET]);
    }

    // -----------------------------------------------------------------------
    // 第四步：回溯还原最优方案
    // -----------------------------------------------------------------------
    /**
     * 从状态 (0, BUDGET) 出发，依据 bestX 逐阶段还原最优投入量。
     *   1. x* = bestX[i][rem]      → 本阶段最优投入量
     *   2. 累加 r[i][x*]           → 本阶段 NPV
     *   3. rem -= x*               → 更新剩余资金，进入下一阶段
     * 本题无残值，最终剩余资金 NPV = 0。
     */
    static void step4_backtrack() {
        System.out.println("【第四步】回溯还原最优资源分配方案");
        System.out.printf("  %-8s %-12s %-12s %-10s%n",
                "投资项目", "投入资金(单位)", "获得NPV(千$)", "剩余资金");
        System.out.println("  " + dashes(46));

        int    rem   = BUDGET;  // 当前剩余资金
        double total = 0.0;     // 累计总 NPV

        for (int i = 0; i < N; i++) {
            int    x   = bestX[i][rem];  // 查表得最优投入量
            double npv = r[i][x];        // 本阶段 NPV
            rem   -= x;
            total += npv;
            System.out.printf("  项目 %-3d  %-14d %-14.1f %-10d%n",
                    i + 1, x, npv, rem);
        }

        System.out.println("  " + dashes(46));
        System.out.printf("  剩余资金：%d 单位（无残值，NPV = 0）%n", rem);
        System.out.println();
        System.out.printf("  最优总 NPV = %.2f 千美元%n", total);
        System.out.println("===========================================================");
    }
}
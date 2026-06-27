/**
 * 运筹学——动态规划
 * 问题4：最短路径问题（Shortest Path Problem）
 *
 * 【问题描述】
 *   Joe 从纽约（城市1）驾车前往洛杉矶（城市10），共需 4 天。
 *   途中可在朋友家借宿，朋友所在城市如下：
 *     第1天可达：哥伦布斯(2)、纳什维尔(3)、路易斯维尔(4)
 *     第2天可达：堪萨斯城(5)、奥马哈(6)、达拉斯(7)
 *     第3天可达：圣安东尼奥(8)、丹佛(9)
 *     第4天终点：洛杉矶(10)
 *   目标：选择最短总里程的行驶路线。
 *
 * 【DP 建模】
 *   阶段 t    ：行驶天数（t = 4 → 1，逆序回推）
 *   状态 i    ：当前所在城市编号
 *   决策 j    ：下一步前往的城市
 *   递推方程  ：f[i] = min{ dist[i][j] + f[j] }，j 为 i 的后继城市
 *   终止条件  ：f[10] = 0（已到达洛杉矶，里程为 0）
 */
class ShortestPath {

    // -----------------------------------------------------------------------
    // 问题参数
    // -----------------------------------------------------------------------

    /** 城市总数（城市编号 1~10，用下标 0~9 表示） */
    static final int CITY_COUNT = 10;

    /** 不可达标记（用极大值代替无穷大） */
    static final int INF = Integer.MAX_VALUE / 2;

    /**
     * 城市名称（下标 0~9 对应城市 1~10）。
     */
    static final String[] cityName = {
            "纽约",      // 城市 1（出发点）
            "哥伦布斯",   // 城市 2
            "纳什维尔",   // 城市 3
            "路易斯维尔", // 城市 4
            "堪萨斯城",   // 城市 5
            "奥马哈",     // 城市 6
            "达拉斯",     // 城市 7
            "圣安东尼奥", // 城市 8
            "丹佛",       // 城市 9
            "洛杉矶"      // 城市 10（终点）
    };

    /**
     * 城市间距离表 dist[i][j]（英里）。
     * 下标 0~9 对应城市 1~10。
     * INF 表示两城市之间不可直达。
     * 数据来源：PPT 原题。
     */
    static final int[][] dist = {
            // 城市1  城市2  城市3  城市4  城市5  城市6  城市7  城市8  城市9  城市10
            { INF,   460,   900,   800,   INF,   INF,   INF,   INF,   INF,   INF }, // 城市1 纽约
            { INF,   INF,   INF,   INF,   530,   580,  1170,   INF,   INF,   INF }, // 城市2 哥伦布斯
            { INF,   INF,   INF,   INF,   600,   820,   780,   INF,   INF,   INF }, // 城市3 纳什维尔
            { INF,   INF,   INF,   INF,   490,   680,   950,   INF,   INF,   INF }, // 城市4 路易斯维尔
            { INF,   INF,   INF,   INF,   INF,   INF,   INF,   780,   600,   INF }, // 城市5 堪萨斯城
            { INF,   INF,   INF,   INF,   INF,   INF,   INF,  1020,   500,   INF }, // 城市6 奥马哈
            { INF,   INF,   INF,   INF,   INF,   INF,   INF,   430,  1030,   INF }, // 城市7 达拉斯
            { INF,   INF,   INF,   INF,   INF,   INF,   INF,   INF,   INF,  1390 }, // 城市8 圣安东尼奥
            { INF,   INF,   INF,   INF,   INF,   INF,   INF,   INF,   INF,  1030 }, // 城市9 丹佛
            { INF,   INF,   INF,   INF,   INF,   INF,   INF,   INF,   INF,   INF }, // 城市10 洛杉矶
    };

    /**
     * 每个阶段包含的城市（按天数分组，下标 0~9 对应城市 1~10）。
     * 逆序回推时依次处理：阶段4 → 阶段3 → 阶段2 → 阶段1。
     */
    static final int[][] stages = {
            { 7, 8 },        // 阶段4：圣安东尼奥(8)、丹佛(9)  → 对应下标 7,8
            { 4, 5, 6 },     // 阶段3：堪萨斯城(5)、奥马哈(6)、达拉斯(7) → 下标 4,5,6
            { 1, 2, 3 },     // 阶段2：哥伦布斯(2)、纳什维尔(3)、路易斯维尔(4) → 下标 1,2,3
            { 0 }            // 阶段1：纽约(1) → 下标 0
    };

    // -----------------------------------------------------------------------
    // DP 表
    // -----------------------------------------------------------------------

    /**
     * f[i]：从城市 i（下标）出发到洛杉矶的最短距离（英里）。
     * 终止条件：f[9] = 0（洛杉矶到自身距离为 0）。
     */
    static int[] f = new int[CITY_COUNT];

    /**
     * next[i]：从城市 i 出发，最优路径上的下一个城市（下标）。
     * 用于最后回溯还原完整路线。
     */
    static int[] next = new int[CITY_COUNT];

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
        System.out.println("║      运筹学·动态规划 —— 最短路径问题 Shortest Path     ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println("  出发地：纽约（城市1）  |  目的地：洛杉矶（城市10）");
        System.out.println("  行程：共 4 天，每晚在朋友家借宿，求最短总里程路线。");
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第一步：设置终止条件
    // -----------------------------------------------------------------------
    /**
     * 终点洛杉矶（下标9）到自身距离为 0，其余城市初始化为 INF。
     * 这是后向递推的"起始基准"。
     */
    static void step1_setTerminalCondition() {
        System.out.println("【第一步】设置终止条件：f[洛杉矶] = 0");
        for (int i = 0; i < CITY_COUNT; i++) {
            f[i]    = INF;  // 初始化所有城市距离为无穷大
            next[i] = -1;   // 初始化后继城市为空
        }
        f[9] = 0;  // 终点洛杉矶距离为 0
        System.out.println("  f[洛杉矶(10)] = 0，其余城市初始化为 INF。\n");
    }

    // -----------------------------------------------------------------------
    // 第二步：后向递推
    // -----------------------------------------------------------------------
    /**
     * 核心 DP 递推，从阶段4（圣安东尼奥/丹佛）逐步回推到阶段1（纽约）。
     *
     * 对每个阶段的每个城市 i，枚举所有后继城市 j：
     *   - 合法条件  ：dist[i][j] < INF（存在直达道路）
     *   - 到达总里程 = dist[i][j] + f[j]
     *   - 取最小值更新 f[i]，记录最优后继 next[i]
     */
    static void step2_backwardInduction() {
        System.out.println("【第二步】后向递推（阶段4 → 阶段1）");

        // stages 数组已按逆序排列（阶段4 → 阶段1），依次处理
        for (int t = 0; t < stages.length; t++) {
            int stageNum = 4 - t;  // 对应的实际阶段编号（4,3,2,1）
            System.out.printf("%n  -- 阶段 %d  f[i] = min{ dist[i][j] + f[j] } --%n", stageNum);
            System.out.printf("  %-14s %-14s %-12s %-14s %-12s%n",
                    "城市 i", "后继城市 j*", "dist[i][j*]", "f[j*]", "f[i]");
            System.out.println("  " + dashes(64));

            for (int i : stages[t]) {
                int minDist = INF;
                int optJ    = -1;

                // 枚举所有后继城市 j
                for (int j = 0; j < CITY_COUNT; j++) {
                    if (dist[i][j] < INF && f[j] < INF) {
                        int total = dist[i][j] + f[j];
                        if (total < minDist) {
                            minDist = total;
                            optJ    = j;
                        }
                    }
                }

                f[i]    = minDist;  // 存储最短距离
                next[i] = optJ;     // 存储最优后继城市

                System.out.printf("  %-14s %-14s %-12d %-14d %-12d%n",
                        cityName[i] + "(" + (i + 1) + ")",
                        optJ >= 0 ? cityName[optJ] + "(" + (optJ + 1) + ")" : "—",
                        optJ >= 0 ? dist[i][optJ] : 0,
                        optJ >= 0 ? f[optJ] : 0,
                        f[i]);
            }
        }
        System.out.println();
    }

    // -----------------------------------------------------------------------
    // 第三步：输出最短总里程
    // -----------------------------------------------------------------------
    /**
     * f[0] 即为：从纽约出发到洛杉矶的最短总里程。
     */
    static void step3_printOptimalValue() {
        System.out.println("【第三步】最短总里程");
        System.out.printf("  f[纽约(1)] = %d 英里%n%n", f[0]);
    }

    // -----------------------------------------------------------------------
    // 第四步：回溯还原最优路线
    // -----------------------------------------------------------------------
    /**
     * 从纽约（下标0）出发，沿 next 数组逐城市追踪，直到到达洛杉矶（下标9）。
     */
    static void step4_backtrack() {
        System.out.println("【第四步】回溯还原最优行驶路线");
        System.out.printf("  %-6s %-14s %-14s %-12s%n",
                "第N天", "出发城市", "到达城市", "当日里程(英里)");
        System.out.println("  " + dashes(50));

        int cur   = 0;    // 当前城市（从纽约出发）
        int day   = 1;    // 天数计数
        int total = 0;    // 累计总里程

        while (cur != 9) {
            int nxt  = next[cur];           // 下一站城市
            int mile = dist[cur][nxt];      // 当日里程
            total += mile;
            System.out.printf("  第%d天  %-14s %-14s %-12d%n",
                    day,
                    cityName[cur] + "(" + (cur + 1) + ")",
                    cityName[nxt] + "(" + (nxt + 1) + ")",
                    mile);
            cur = nxt;
            day++;
        }

        System.out.println("  " + dashes(50));
        System.out.printf("  最短总里程 = %d 英里%n", total);
        System.out.println("=======================================================");
    }
}
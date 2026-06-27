/**
 * 运筹学——动态规划
 * TSP 算法性能测试（大规模算例）
 *
 * 【算法复杂度】
 *   时间：O(N² × 2^N)
 *   空间：O(N × 2^N)
 *   建议 N ≤ 22，否则可能 OOM 或耗时过长。
 *
 * 【用法】
 *   修改 main 中的 TEST_N 即可切换城市规模。
 *   实测数据：
 *     N=15: ~0.1s,    N=20: ~3-5s
 *     N=21: ~20s,     N=22: ~80s
 *     N=23: ~5min+ (内存 ~770MB),  N≥24: 大概率OOM
 */

import java.util.Random;

class TSPBenchmark {

    // ====================================================================
    // 可配置参数
    // ====================================================================

    /** 要测试的城市数量（含起点城市0），修改此值测试不同规模 */
    static final int TEST_N = 15;

    /** 随机距离的上限（不含），距离范围 [1, MAX_DIST) */
    static final int MAX_DIST = 100;

    /** 随机种子（固定可复现结果，设为 0 则用系统时间随机） */
    static final long RANDOM_SEED = 42;

    // ====================================================================
    // 运行时变量
    // ====================================================================

    static int N;                          // 实际城市数
    static int[][] dist;                   // 距离矩阵 [N][N]
    static int[][] dp;                     // DP 表
    static int[][] dpNext;                 // 回溯路径

    public static void main(String[] args) {

        // -------- 允许命令行覆盖城市数 --------
        if (args.length > 0) {
            N = Integer.parseInt(args[0]);
        } else {
            N = TEST_N;
        }

        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║       运筹学·动态规划 —— TSP 大规模性能测试              ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.printf("  城市数 N = %d（含起点）%n", N);
        System.out.printf("  状态数   = %d × 2^%d = %,d%n",
                N, N - 1, (long) N * (1L << (N - 1)));
        System.out.printf("  DP 内存  ≈ %,.2f MB%n",
                (N * (1L << (N - 1)) * 4.0) / (1024 * 1024));
        System.out.println();

        // 1. 生成随机距离矩阵
        generateDistances();

        // 2. 分配 DP 表
        System.out.print("  分配 DP 表... ");
        long memBefore = Runtime.getRuntime().totalMemory()
                       - Runtime.getRuntime().freeMemory();
        try {
            dp     = new int[N][1 << (N - 1)];
            dpNext = new int[N][1 << (N - 1)];
        } catch (OutOfMemoryError e) {
            System.out.println("❌ 内存不足！请减小 N 或增加 JVM 堆内存 (-Xmx)。");
            return;
        }
        long memAfter = Runtime.getRuntime().totalMemory()
                      - Runtime.getRuntime().freeMemory();
        System.out.printf("完成 (实际占用 ≈ %,.2f MB)%n",
                (memAfter - memBefore) / (1024.0 * 1024.0));

        // 3. DP 求解并计时
        System.out.print("  DP 求解中... ");
        long t0 = System.nanoTime();
        solve();
        long t1 = System.nanoTime();
        double elapsedSec = (t1 - t0) / 1_000_000_000.0;
        System.out.printf("完成！%n%n");

        // 4. 输出结果
        printResult(elapsedSec);
    }

    // ====================================================================
    // 生成随机对称距离矩阵
    // ====================================================================
    static void generateDistances() {
        Random rand = (RANDOM_SEED != 0) ? new Random(RANDOM_SEED) : new Random();
        dist = new int[N][N];

        for (int i = 0; i < N; i++) {
            dist[i][i] = 0;
            for (int j = i + 1; j < N; j++) {
                int d = rand.nextInt(MAX_DIST - 1) + 1;  // 1 ~ MAX_DIST-1
                dist[i][j] = d;
                dist[j][i] = d;
            }
        }

        // 打印距离矩阵（N ≤ 10 时显示，否则只显示摘要）
        if (N <= 10) {
            System.out.println("  距离矩阵：");
            System.out.printf("  %6s", "");
            for (int j = 0; j < N; j++) System.out.printf("%6d", j);
            System.out.println();
            for (int i = 0; i < N; i++) {
                System.out.printf("  %6d", i);
                for (int j = 0; j < N; j++) System.out.printf("%6d", dist[i][j]);
                System.out.println();
            }
        } else {
            System.out.println("  距离矩阵：已生成 " + N + "×" + N + " 随机对称矩阵（省略显示）");
        }
        System.out.println();
    }

    // ====================================================================
    // DP 求解（同原算法，精简输出版本）
    // ====================================================================
    static void solve() {
        int fullMask = (1 << (N - 1)) - 1;
        int INF = Integer.MAX_VALUE / 2;

        // 初始化
        for (int i = 0; i < N; i++) {
            for (int mask = 0; mask < (1 << (N - 1)); mask++) {
                dp[i][mask]     = INF;
                dpNext[i][mask] = -1;
            }
        }

        // 终止条件：全部访问后返回起点城市0
        for (int i = 1; i < N; i++) {
            dp[i][fullMask]     = dist[i][0];
            dpNext[i][fullMask] = 0;
        }

        // 后向递推：按 mask 中 1 的个数从 N-2 递减到 0
        for (int bits = N - 2; bits >= 0; bits--) {
            for (int mask = 0; mask <= fullMask; mask++) {
                if (Integer.bitCount(mask) != bits) continue;

                for (int i = 1; i < N; i++) {
                    // i 必须在 mask 中（bits > 0 时），或 mask 为空（bits==0）时准备出发
                    if (bits > 0 && (mask & (1 << (i - 1))) == 0) continue;

                    int curMask = (bits == 0) ? (1 << (i - 1)) : mask;
                    int minVal  = INF;
                    int optJ    = -1;

                    for (int j = 1; j < N; j++) {
                        if ((curMask & (1 << (j - 1))) != 0) continue;
                        int nextMask = curMask | (1 << (j - 1));
                        int val = dist[i][j] + dp[j][nextMask];
                        if (val < minVal) {
                            minVal = val;
                            optJ   = j;
                        }
                    }

                    if (optJ != -1) {
                        dp[i][curMask]     = minVal;
                        dpNext[i][curMask] = optJ;
                    }
                }
            }
        }
    }

    // ====================================================================
    // 输出结果（含最优路径回溯）
    // ====================================================================
    static void printResult(double elapsedSec) {
        int INF = Integer.MAX_VALUE / 2;

        // 从起点0出发，枚举第一站
        int minTotal = INF;
        int optFirst = -1;
        for (int j = 1; j < N; j++) {
            int maskJ = 1 << (j - 1);
            int total = dist[0][j] + dp[j][maskJ];
            if (total < minTotal) { minTotal = total; optFirst = j; }
        }

        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                      测试结果                             ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.printf("  城市数量     : %d%n", N);
        System.out.printf("  最优总距离   : %d%n", minTotal);
        System.out.printf("  DP 求解耗时  : %.3f 秒", elapsedSec);

        // 耗时分级
        if (elapsedSec < 1.0)       System.out.println("  (⚡ 极快)");
        else if (elapsedSec < 10.0) System.out.println("  (✓ 正常)");
        else if (elapsedSec < 60.0) System.out.println("  (⚠ 较慢)");
        else                         System.out.println("  (❌ 很慢)");

        System.out.println();

        // 回溯路径
        if (N <= 25) {
            System.out.println("  最优路径：");
            System.out.print("    0");
            int cur  = 0;
            int mask = 0;
            int next = optFirst;

            while (next != 0 && next != -1) {
                System.out.printf(" → %d", next);
                cur  = next;
                mask |= (1 << (cur - 1));
                next = dpNext[cur][mask];
            }
            System.out.println(" → 0");
        }
        System.out.println("==============================================================");
    }
}

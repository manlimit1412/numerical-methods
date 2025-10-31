import java.util.*;

public class lab8n7 {
    static List<Integer>[] stationToLines;
    static List<Integer>[] lineToStations;
    static int N, M;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        N = sc.nextInt();
        M = sc.nextInt();

        stationToLines = new ArrayList[N + 1];
        for (int i = 1; i <= N; i++) stationToLines[i] = new ArrayList<>();
        lineToStations = new ArrayList[M + 1];
        for (int i = 1; i <= M; i++) lineToStations[i] = new ArrayList<>();

        for (int i = 1; i <= M; i++) {
            int k = sc.nextInt();
            for (int j = 0; j < k; j++) {
                int st = sc.nextInt();
                stationToLines[st].add(i);
                lineToStations[i].add(st);
            }
        }

        int Q = sc.nextInt();
        while (Q-- > 0) {
            int A = sc.nextInt();
            int B = sc.nextInt();
            int result = bfs(A, B);
            if (result == -1) System.out.println("impossible");
            else System.out.println(result);
        }
    }
    static int bfs(int A, int B) {
        if (A == B) return 0;

        Queue<int[]> q = new LinkedList<>();
        boolean[] visitedStation = new boolean[N + 1];
        boolean[] visitedLine = new boolean[M + 1];

        q.add(new int[]{A, 0});
        visitedStation[A] = true;

        while (!q.isEmpty()) {
            int[] cur = q.poll();
            int node = cur[0];
            int dist = cur[1];

            if (node == B) return dist / 2 - 1 < 0 ? 0 : dist / 2 - 1;

            if (node <= N) {
                for (int line : stationToLines[node]) {
                    if (!visitedLine[line]) {
                        visitedLine[line] = true;
                        q.add(new int[]{N + line, dist + 1});
                    }
                }
            } 
            else {
                int line = node - N;
                for (int st : lineToStations[line]) {
                    if (!visitedStation[st]) {
                        visitedStation[st] = true;
                        q.add(new int[]{st, dist + 1});
                    }
                }
            }
        }
        return -1;
    }
}
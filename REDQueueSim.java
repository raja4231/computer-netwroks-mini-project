import java.util.Random;

public class REDQueueSim {

    // RED parameters
    static final double MIN_TH = 5;
    static final double MAX_TH = 15;
    static final double MAX_P = 0.1;
    static final double W_Q = 0.002;
    static final int BUFFER_SIZE = 20;

    // Simulation parameters
    static final int NUM_PACKETS = 200;
    static final double ARRIVAL_RATE = 0.7;

    public static void main(String[] args) {
        Random rand = new Random();
        double qAvg = 0.0;
        int queueLen = 0;
        int dropped = 0;
        int accepted = 0;

        System.out.printf("%-10s %-15s %-15s %-10s%n", "Time", "Queue Len", "Avg Queue", "Action");

        for (int t = 1; t <= NUM_PACKETS; t++) {
            boolean packetArrived = rand.nextDouble() < ARRIVAL_RATE;

            if (packetArrived) {
                qAvg = (1 - W_Q) * qAvg + W_Q * queueLen;
                double dropProb = calculateDropProbability(qAvg);

                if (rand.nextDouble() < dropProb || queueLen >= BUFFER_SIZE) {
                    dropped++;
                    System.out.printf("%-10d %-15d %-15.2f %-10s%n", t, queueLen, qAvg, "DROP");
                } else {
                    accepted++;
                    queueLen++;
                    System.out.printf("%-10d %-15d %-15.2f %-10s%n", t, queueLen, qAvg, "ACCEPT");
                }
            } else {
                if (queueLen > 0) queueLen--;
                qAvg = (1 - W_Q) * qAvg + W_Q * queueLen;
            }
        }

        System.out.println("\n--- Simulation Summary ---");
        System.out.println("Total Packets: " + NUM_PACKETS);
        System.out.println("Accepted: " + accepted);
        System.out.println("Dropped: " + dropped);
        System.out.printf("Drop Rate: %.2f%%\n", (dropped * 100.0 / NUM_PACKETS));
    }

    private static double calculateDropProbability(double qAvg) {
        if (qAvg < MIN_TH) return 0.0;
        else if (qAvg > MAX_TH) return 1.0;
        else return MAX_P * (qAvg - MIN_TH) / (MAX_TH - MIN_TH);
    }
}
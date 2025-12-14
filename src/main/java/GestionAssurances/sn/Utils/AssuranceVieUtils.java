package GestionAssurances.sn.Utils;

public class AssuranceVieUtils {

    private static double getTauxParAge(Integer age) {
        if (age >= 18 && age <= 30) {
            return 2.0; // 2‰
        } else if (age >= 31 && age <= 40) {
            return 3.0; // 3‰
        } else if (age >= 41 && age <= 50) {
            return 5.0; // 5‰
        } else if (age >= 51 && age <= 60) {
            return 8.0; // 8‰
        } else if (age >= 61 && age <= 70) {
            return 12.0; // 12‰
        } else if (age >= 71 && age <= 80) {
            return 15.0; // 15‰
        }

        throw new IllegalArgumentException("L'age requis est entre 18 et 80ans: " + age);
    }

    public static double calculerPrime(Integer age, Integer capital) {
        double tauxPourMille = getTauxParAge(age);

        double primeAnnuelle = (capital * tauxPourMille) / 1000;

        return primeAnnuelle;

    }

    }

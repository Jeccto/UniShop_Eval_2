package tn.unishop.exception;

/** Erreur métier portant le code HTTP à renvoyer. */
public class MetierException extends IllegalArgumentException {
    private final int status;
    public MetierException(int status, String message) { super(message); this.status = status; }
    public int getStatus() { return status; }
}

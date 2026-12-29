import java.io.Serializable;

public record Gift(int giftId, String giftName, String category,
                   double price, int stockQty) implements Serializable {
    public int getId() { return giftId; }
    public String getGiftName() { return giftName; }
    public String toString() { return giftName + " (#" + giftId + ")"; }
}

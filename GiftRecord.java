import java.io.Serializable;

// One exchange connects exactly one person to one gift.
public record GiftRecord(int recordId, int personId, int giftId,
                         String occasion, Date dateGiven, Direction direction,
                         String notes) implements Serializable {
    public int getId() { return recordId; }
    public Date getDateGiven() { return dateGiven; }
    public Direction getDirection() { return direction; }
}

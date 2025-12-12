package slms.domain;

import java.util.ArrayList;
import java.util.List;

public class User {
    private final String userId;
    private final String name;
    private final String email;
    private final String contactNumber;
    private final MembershipType membershipType;
    private final List<BorrowRecord> borrowHistory = new ArrayList<>();

    public User(String userId, String name, String email, String contactNumber, MembershipType membershipType) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.contactNumber = contactNumber;
        this.membershipType = membershipType;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    public List<BorrowRecord> getBorrowHistory() {
        return borrowHistory;
    }
}

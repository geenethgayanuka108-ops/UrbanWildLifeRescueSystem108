package model;

import exception.InvalidDataException;

/**
 * The person who reports an incident. It can be a member of the public or a staff member.
 */
public class Reporter {

    private String name;
    private String contactDetails;
    private boolean staffMember;

    public Reporter(String name, String contactDetails, boolean staffMember) throws InvalidDataException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Reporter name must not be empty.");
        }
        if (contactDetails == null || contactDetails.trim().isEmpty()) {
            throw new InvalidDataException("Reporter contact details must not be empty.");
        }
        this.name = name.trim();
        this.contactDetails = contactDetails.trim();
        this.staffMember = staffMember;
    }

    public String getName() {
        return name;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public boolean isStaffMember() {
        return staffMember;
    }

    @Override
    public String toString() {
        String type = staffMember ? "Staff Member" : "Member of Public";
        return name + " (" + contactDetails + ", " + type + ")";
    }
}

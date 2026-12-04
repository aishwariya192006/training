package com.library.lms.enums;

public enum MembershipTier {
    STANDARD(3, 14),
    PREMIUM(5, 21),
    FACULTY(8, 30);

    private final int defaultBorrowLimit;
    private final int defaultLoanDays;

    MembershipTier(int defaultBorrowLimit, int defaultLoanDays) {
        this.defaultBorrowLimit = defaultBorrowLimit;
        this.defaultLoanDays = defaultLoanDays;
    }

    public int getDefaultBorrowLimit() {
        return defaultBorrowLimit;
    }

    public int getDefaultLoanDays() {
        return defaultLoanDays;
    }
}

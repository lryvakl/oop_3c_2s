package com.testing.dao;

public final class DaoFactory {
    private static final UserDao USER = new UserDao();
    private static final SubjectDao SUBJECT = new SubjectDao();
    private static final TestDao TEST = new TestDao();
    private static final AttemptDao ATTEMPT = new AttemptDao();

    private DaoFactory() {}
    public static UserDao users()    { return USER; }
    public static SubjectDao subjects() { return SUBJECT; }
    public static TestDao tests()    { return TEST; }
    public static AttemptDao attempts() { return ATTEMPT; }
}

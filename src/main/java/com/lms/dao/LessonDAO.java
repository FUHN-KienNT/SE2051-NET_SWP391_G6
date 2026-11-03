package com.lms.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class LessonDAO extends DBContext {

    public Optional<LessonContent> findContent(long courseId, long lessonId) throws SQLException {
        String sql = "SELECT content, video_url FROM lesson WHERE course_id = ? AND lesson_id = ?";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, courseId);
            statement.setLong(2, lessonId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(new LessonContent(
                        resultSet.getString("content"), resultSet.getString("video_url")));
            }
        }
    }

    public boolean updateContent(long courseId, long lessonId, String content, String videoUrl)
            throws SQLException {
        String sql = "UPDATE lesson SET content = ?, video_url = ? WHERE course_id = ? AND lesson_id = ?";
        try (Connection connection = openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, content);
            statement.setString(2, videoUrl);
            statement.setLong(3, courseId);
            statement.setLong(4, lessonId);
            return statement.executeUpdate() == 1;
        }
    }

    public record LessonContent(String content, String videoUrl) {

    }
}

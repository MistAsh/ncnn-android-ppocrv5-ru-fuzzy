package com.tencent.ppocrv5ncnn;

import android.util.Log;

import com.tencent.ppocrv5ncnn.db.DbManager;
import com.tencent.ppocrv5ncnn.db.Department;

import java.util.List;

import info.debatty.java.stringsimilarity.JaroWinkler;

public class RecognitionMatcher {

    private static final String TAG = "RecognitionMatcher";
    private static final JaroWinkler SIMILARITY = new JaroWinkler();
    private static final double MATCH_THRESHOLD = 0.8;


    public static Department findBestMatch(String recognizedText, DbManager dbManager) {
        Department bestMatch = null;
        double bestOverallScore = 0.0;

        // Pre-process the recognized text: lowercase and remove all whitespace.
        // This helps in finding matches even if words are concatenated.
        String haystack = recognizedText.toLowerCase().replaceAll("\\s+", "");

        if (haystack.isEmpty()) {
            return null;
        }

        Log.d(TAG, "Searching for match in processed text: '" + haystack + "'");

        List<Department> departments = dbManager.getAllDepartments();

        for (Department department : departments) {
            // Also preprocess the needle in the same way as the haystack
            String needle = department.getName().toLowerCase().replaceAll("\\s+", "");
            double bestScoreForDept = 0.0;

            // Check for substrings that are close in length to the department name.
            // This handles some OCR inaccuracies.
            for (int len = needle.length() - 1; len <= needle.length() + 2; len++) {
                // Allow for a slightly larger variation
                if (len <= 0 || len > haystack.length()) continue;

                // Slide a window of length 'len' across the haystack
                for (int i = 0; i <= haystack.length() - len; i++) {
                    String substring = haystack.substring(i, i + len);
                    double score = SIMILARITY.similarity(needle, substring);

                    if (score > bestScoreForDept) {
                        bestScoreForDept = score;
                    }
                }
            }

            Log.d(TAG, "Best similarity score for department '" + department.getName() + "' is " + bestScoreForDept);

            if (bestScoreForDept > bestOverallScore) {
                bestOverallScore = bestScoreForDept;
                bestMatch = department;
            }
        }

        if (bestMatch != null) {
            Log.d(TAG, "Best overall match is '" + bestMatch.getName() + "' with score " + bestOverallScore);
            if (bestOverallScore > MATCH_THRESHOLD) {
                Log.d(TAG, "Match score is above threshold (" + MATCH_THRESHOLD + "). Returning department.");
                return bestMatch;
            } else {
                Log.d(TAG, "Match score is below threshold (" + MATCH_THRESHOLD + "). No match.");
            }
        }

        return null;
    }
}

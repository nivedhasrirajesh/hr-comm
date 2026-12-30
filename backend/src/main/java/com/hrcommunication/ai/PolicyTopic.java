package com.hrcommunication.ai;

import java.util.List;

/** One piece of HR information that the assistant is allowed to use. */
public record PolicyTopic(String topic, List<String> keywords, String answer) {
}

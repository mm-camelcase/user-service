package com.mm.user.service;

/**
 * What a client sends to create or change a user. There is no id: the database sets it on a
 * create, and the path names it on an update. An id in the body is ignored.
 */
public record UserRequest(String name, String email) {
}

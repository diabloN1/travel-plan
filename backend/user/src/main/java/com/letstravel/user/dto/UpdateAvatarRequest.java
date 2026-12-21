package com.letstravel.user.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UpdateAvatarRequest(@NotNull UUID mediaId) { }

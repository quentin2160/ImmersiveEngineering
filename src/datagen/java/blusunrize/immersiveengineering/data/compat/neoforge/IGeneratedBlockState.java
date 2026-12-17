/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package blusunrize.immersiveengineering.data.compat.neoforge;

import com.google.gson.JsonObject;
import org.jetbrains.annotations.VisibleForTesting;

@VisibleForTesting
public interface IGeneratedBlockState {
    JsonObject toJson();
}

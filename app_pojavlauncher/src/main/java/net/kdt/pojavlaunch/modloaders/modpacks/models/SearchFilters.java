package net.kdt.pojavlaunch.modloaders.modpacks.models;

import org.jetbrains.annotations.Nullable;

/**
 * Search filters, passed to APIs
 */
public class SearchFilters {
    /** Kept for backward compatibility with the existing modpack-creation flow. */
    public boolean isModpack;
    /**
     * Modrinth project_type facet value: "modpack", "mod", "resourcepack", or "shader".
     * When set, this takes priority over {@link #isModpack}. Added for the standalone
     * mod/resourcepack/shader browser (installs into an existing instance instead of
     * creating a new modpack profile).
     */
    @Nullable public String projectType;
    public String name;
    @Nullable public String mcVersion;

    /** @return the Modrinth project_type facet value to use for this search. */
    public String resolveProjectType() {
        if (projectType != null && !projectType.isEmpty()) return projectType;
        return isModpack ? "modpack" : "mod";
    }
}

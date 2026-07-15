package net.kdt.pojavlaunch.modloaders.modpacks.api;


import android.content.Context;

import com.kdt.mcgui.ProgressLayout;

import net.kdt.pojavlaunch.PojavApplication;
import git.artdeell.mojo.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.modloaders.modpacks.models.ModDetail;
import net.kdt.pojavlaunch.modloaders.modpacks.models.ModItem;
import net.kdt.pojavlaunch.modloaders.modpacks.models.SearchFilters;
import net.kdt.pojavlaunch.modloaders.modpacks.models.SearchResult;

import java.io.File;
import java.io.IOException;

/**
 *
 */
public interface ModpackApi {

    /**
     * @param searchFilters Filters
     * @param previousPageResult The result from the previous page
     * @return the list of mod items from specified offset
     */
    SearchResult searchMod(SearchFilters searchFilters, SearchResult previousPageResult);

    /**
     * @param searchFilters Filters
     * @return A list of mod items
     */
    default SearchResult searchMod(SearchFilters searchFilters) {
        return searchMod(searchFilters, null);
    }

    /**
     * Fetch the mod details
     * @param item The moditem that was selected
     * @return Detailed data about a mod(pack)
     */
    ModDetail getModDetails(ModItem item);

    /**
     * Download and install the modpack
     * @param modDetail The mod detail data
     * @param selectedVersion The selected version
     */
    default void handleModpackInstallation(Context context, ModDetail modDetail, int selectedVersion) {
        // Doing this here since when starting installation, the progress does not start immediately
        // which may lead to two concurrent installations (very bad)
        ProgressLayout.setProgress(ProgressLayout.INSTALL_MODPACK, 0, R.string.global_waiting);
        PojavApplication.sExecutorService.execute(() -> {
            try {
                installModpack(modDetail, selectedVersion);
            }catch (IOException e) {
                Tools.showErrorRemote(context, R.string.modpack_install_download_failed, e);
            }
        });
    }

    ModLoader installLocalModpack(String modpackName, File modpackFile, String icon) throws IOException;

    /**
     * Install the mod(pack).
     * May require the download of additional files.
     * May requires launching the installation of a modloader
     * @param modDetail The mod detail data
     * @param selectedVersion The selected version
     */
    ModLoader installModpack(ModDetail modDetail, int selectedVersion) throws IOException;

    /**
     * Download a single mod / resource pack / shader straight into an existing instance's
     * game directory (mods/, resourcepacks/, or shaderpacks/ subfolder). Unlike installModpack,
     * this does not create a new profile or unpack anything.
     * @param modDetail The mod detail data
     * @param selectedVersion The selected version
     * @param projectType "mod", "resourcepack", or "shader"
     * @param instanceGameDir the target instance's game directory
     * @return the file the content was saved to
     */
    default File installContentIntoInstance(ModDetail modDetail, int selectedVersion,
                                             String projectType, File instanceGameDir) throws IOException, InterruptedException {
        throw new IOException("This mod source does not support installing directly into an instance.");
    }

    /**
     * Same threading/progress pattern as handleModpackInstallation, but targets an existing
     * instance's game directory instead of creating a new modpack profile.
     */
    default void handleContentInstallation(Context context, ModDetail modDetail, int selectedVersion,
                                            String projectType, File instanceGameDir, ContentInstallCallback callback) {
        ProgressLayout.setProgress(ProgressLayout.INSTALL_MODPACK, 0, R.string.global_waiting);
        PojavApplication.sExecutorService.execute(() -> {
            try {
                File result = installContentIntoInstance(modDetail, selectedVersion, projectType, instanceGameDir);
                callback.onInstallSuccess(result);
            } catch (IOException | InterruptedException e) {
                Tools.showErrorRemote(context, R.string.modpack_install_download_failed, e);
            } finally {
                ProgressLayout.clearProgress(ProgressLayout.INSTALL_MODPACK);
            }
        });
    }

    /** Callback so the UI can react once a single-file install finishes (e.g. show a toast). */
    interface ContentInstallCallback {
        void onInstallSuccess(File installedFile);
    }
}

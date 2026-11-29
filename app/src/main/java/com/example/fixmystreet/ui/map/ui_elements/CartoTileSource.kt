package com.example.fixmystreet.ui.map.ui_elements

import com.example.fixmystreet.BuildConfig
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy

class CartoTileSource : OnlineTileSourceBase(
    "CartoVoyager",
    0,
    20,
    256,
    ".png",
    arrayOf("https://basemaps.cartocdn.com/rastertiles/voyager/")
) {
    override fun getTileURLString(
        pMapTileIndex: Long
    ): String {
        val zoom = org.osmdroid.util.MapTileIndex.getZoom(pMapTileIndex)
        val x = org.osmdroid.util.MapTileIndex.getX(pMapTileIndex)
        val y = org.osmdroid.util.MapTileIndex.getY(pMapTileIndex)

        return "${baseUrl}${zoom}/${x}/${y}.png?key=${BuildConfig.CARTO_API_KEY}"
    }
}
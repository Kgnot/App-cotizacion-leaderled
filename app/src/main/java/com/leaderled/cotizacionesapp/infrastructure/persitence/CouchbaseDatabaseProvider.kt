package com.leaderled.cotizacionesapp.infrastructure.persitence

import android.content.Context
import com.couchbase.lite.CouchbaseLite
import com.couchbase.lite.Database
import com.couchbase.lite.Collection

object CouchbaseDatabaseProvider {
    private var database: Database? = null

    fun initialize(context: Context) {
        if (database != null) return
        CouchbaseLite.init(context)
        database = Database("quotes_leaderled")
    }

    fun resetDatabase(){
        database?.delete()
        database = Database("quotes_leaderled")
    }
    fun defaultCollection(): Collection =
        (database ?: error("CouchbaseDatabaseProvider.initialize() must be called before use"))
            .defaultCollection
}
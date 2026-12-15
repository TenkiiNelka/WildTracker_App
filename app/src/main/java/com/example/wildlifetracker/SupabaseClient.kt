package com.example.wildlifetracker

//Handles communication with Supabase for
//authentication, storage, and database operations.

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth // <-- Notice this now says .auth.Auth!
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseNetwork {
    val client = createSupabaseClient(
        supabaseUrl = "https://cgifhzauxxgiixghxzvy.supabase.co",
        supabaseKey = "sb_publishable_QVteYcjsQc6NgGmszofg3w_j4_huOH3"
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
    }
}
"use server";
import {redirect} from "next/navigation";
import {createClient} from "@/lib/supabase/server";
export async function updatePassword(formData:FormData){const password=String(formData.get("password")??"");if(!password)redirect("/reset-password?error=missing-password");const supabase=await createClient();const{error}=await supabase.auth.updateUser({password});if(error)redirect("/reset-password?error=update-failed");redirect("/login?updated=1");}

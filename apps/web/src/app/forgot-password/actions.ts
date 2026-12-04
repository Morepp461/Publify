"use server";
import {headers} from "next/headers";
import {redirect} from "next/navigation";
import {createClient} from "@/lib/supabase/server";
export async function requestPasswordReset(formData:FormData){const email=String(formData.get("email")??"").trim();if(!email)redirect("/forgot-password?sent=1");const origin=(await headers()).get("origin")??process.env.NEXT_PUBLIC_SITE_URL;if(!origin)throw new Error("Set NEXT_PUBLIC_SITE_URL or provide a request origin.");const supabase=await createClient();await supabase.auth.resetPasswordForEmail(email,{redirectTo:new URL("/auth/callback?next=%2Freset-password",origin).toString()});redirect("/forgot-password?sent=1");}

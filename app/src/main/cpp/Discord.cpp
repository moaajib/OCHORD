#include <jni.h>
#define DISCORDPP_IMPLEMENTATION
#include "discordpp.h"
#include <memory>
#include <deque>
using namespace discordpp;
namespace {
constexpr uint64_t id = 1587537499729821788ULL;
// All calls and callbacks run on the Android main looper.
std::unique_ptr<Client> client;
unsigned epoch = 0, revision = 0;
std::deque<std::string> events;
std::string refresh;
std::string bytes(JNIEnv* env, jbyteArray b) {
    std::string s(env->GetArrayLength(b), 0);
    env->GetByteArrayRegion(b,0,s.size(),reinterpret_cast<jbyte*>(s.data()));
    return s;
}
Client::TokenExchangeCallback exchange(unsigned gen, bool initial) {
    return [gen,initial](ClientResult r,std::string access,std::string next,AuthorizationTokenType type,int32_t,std::string) {
        if (epoch != gen) return;
        if (!r.Successful() || access.empty()) { events.emplace_back("failed"); return; }
        if (!next.empty()) {
            refresh = next;
            events.push_back("refresh:" + next);
        }
        client->UpdateToken(type,access,[gen,initial](ClientResult result) {
            if (epoch != gen) return;
            if (!result.Successful()) events.emplace_back("failed");
            else if (initial) client->Connect();
        });
    };
}
}
#define API(name) Java_com_music_ochord_data_discord_SocialSdk_##name
extern "C" JNIEXPORT void JNICALL API(start)(JNIEnv* env,jobject,jboolean local,jbyteArray saved) {
    auto gen = ++epoch;
    events.clear();
    refresh = bytes(env,saved);
    client = std::make_unique<Client>();
    client->SetApplicationId(id);
    if (local) { events.emplace_back("local"); return; }
    client->SetStatusChangedCallback([gen](Client::Status s,Client::Error,int32_t) {
        if (gen != epoch) return;
        if (s == Client::Status::Ready) events.push_back("ready:" + client->GetCurrentUser().Username());
        if (s == Client::Status::Disconnected) events.emplace_back("failed");
    });
    client->SetTokenExpirationCallback([gen]() {
        if (gen == epoch) client->RefreshToken(id,refresh,exchange(gen,false));
    });
    if (!refresh.empty()) { client->RefreshToken(id,refresh,exchange(gen,true)); return; }
    auto verifier = client->CreateAuthorizationCodeVerifier();
    AuthorizationArgs args;
    args.SetClientId(id);
    args.SetScopes(Client::GetDefaultPresenceScopes());
    args.SetCodeChallenge(verifier.Challenge());
    client->Authorize(args,[gen,key=verifier.Verifier()](ClientResult r,std::string code,std::string uri){
        if (epoch != gen) return;
        if (!r.Successful() || code.empty() || uri != "discord-1587537499729821788:/authorize/callback") {
            events.emplace_back("failed"); return;
        }
        client->GetToken(id,code,key,uri,exchange(gen,true));
    });
}
extern "C" JNIEXPORT jbyteArray JNICALL API(poll)(JNIEnv* env,jobject) {
    RunCallbacks();
    if(events.empty()) return nullptr;
    auto e = events.front(); events.pop_front();
    auto data = env->NewByteArray(e.size());
    env->SetByteArrayRegion(data,0,e.size(),reinterpret_cast<const jbyte*>(e.data()));
    return data;
}
extern "C" JNIEXPORT void JNICALL API(clear)(JNIEnv*,jobject) {
    ++revision;
    if(client) client->ClearRichPresence();
}
extern "C" JNIEXPORT void JNICALL API(stop)(JNIEnv*,jobject,jboolean revoke) {
    ++epoch;
    events.clear();
    if(client) {
        client->ClearRichPresence();
        if(revoke && !refresh.empty()) client->RevokeToken(id,refresh,[](ClientResult){});
        client->Disconnect();
    }
    refresh.clear();
}
extern "C" JNIEXPORT void JNICALL API(release)(JNIEnv*,jobject) { client.reset(); }
extern "C" JNIEXPORT void JNICALL API(send)(JNIEnv* env,jobject,jobjectArray fields,jlong start,jlong end,jboolean details,jint type) {
    if(!client) return;
    auto field = [&](int i){return bytes(env,(jbyteArray)env->GetObjectArrayElement(fields,i));};
    Activity a;
    a.SetType(static_cast<ActivityTypes>(type));
    a.SetName(field(0));
    a.SetDetails(field(1));
    if(!field(2).empty()) a.SetState(field(2));
    a.SetStatusDisplayType(details ? StatusDisplayTypes::Details : StatusDisplayTypes::State);
    if(!field(3).empty()) a.SetDetailsUrl(field(3));
    ActivityAssets assets;
    assets.SetLargeImage(field(4).empty() ? "playback" : field(4));
    if(!field(5).empty()) assets.SetLargeText(field(5));
    a.SetAssets(assets);
    for(int i : {6,8}) if(!field(i).empty() && !field(i+1).empty()){
        ActivityButton b; b.SetLabel(field(i)); b.SetUrl(field(i+1)); a.AddButton(b);
    }
    ActivityTimestamps t; t.SetStart(start); if(end>start) t.SetEnd(end); a.SetTimestamps(t);
    client->UpdateRichPresence(a,[gen=epoch,rev=++revision](ClientResult r){
        if(epoch==gen && revision==rev) events.emplace_back(r.Successful()?"published":"rejected");
    });
}

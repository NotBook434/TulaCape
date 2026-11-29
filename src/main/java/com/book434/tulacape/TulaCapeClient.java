package com.book434.tulacape;

import com.book434.tulacape.cape.CapeMemberService;
import net.fabricmc.api.ClientModInitializer;

// kick off the member sync as soon as the client starts
public final class TulaCapeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CapeMemberService.initialize();
    }
}
package com.chrisfull03.ancientwarfare3.npc.trade;

public class POTradeList extends TradeList<Trade> {
	@Override
	protected Trade getNewTrade() {
		return new POTrade();
	}
}

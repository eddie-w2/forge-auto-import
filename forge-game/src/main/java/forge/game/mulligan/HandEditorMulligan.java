package forge.game.mulligan;

import forge.game.card.Card;
import forge.game.card.CardCollection;
import forge.game.card.CardCollectionView;
import forge.game.player.Player;
import forge.game.zone.ZoneType;

/**
 * "Hand Editor": AI players mulligan with the regular London rule. A human player first gets to pick
 * their entire opening hand from their whole deck, then continues with the normal London keep/mulligan flow.
 */
public class HandEditorMulligan extends LondonMulligan {
    public HandEditorMulligan(Player p, boolean firstMullFree) {
        super(p, firstMullFree);
    }

    @Override
    public void beforeFirstMulligan() {
        if (player.getController().isAI()) {
            return;
        }
        final CardCollection hand = new CardCollection(player.getCardsIn(ZoneType.Hand));
        final int handSize = hand.size();
        if (handSize == 0) {
            return;
        }
        final CardCollection unsorted = new CardCollection(hand);
        unsorted.addAll(player.getCardsIn(ZoneType.Library));
        final java.util.List<Card> byName = new java.util.ArrayList<>();
        unsorted.forEach(byName::add);
        byName.sort(java.util.Comparator.comparing((Card c) -> c.getName(), String.CASE_INSENSITIVE_ORDER)
                .thenComparingInt(Card::getId));
        final CardCollection deck = new CardCollection(byName); //alphabetical, so the picker is not in deck order

        final CardCollectionView picked = player.getController().chooseHandEditorCards(deck, handSize);
        final CardCollection chosen = new CardCollection();
        for (final Card c : picked) {
            if (deck.contains(c) && !chosen.contains(c) && chosen.size() < handSize) {
                chosen.add(c);
            }
        }
        for (final Card c : deck) { //top up if the choice was short, so the hand always has the same size
            if (chosen.size() >= handSize) {
                break;
            }
            if (!chosen.contains(c)) {
                chosen.add(c);
            }
        }

        for (final Card c : hand) {
            if (!chosen.contains(c)) {
                player.getGame().getAction().moveToLibrary(c, null);
            }
        }
        for (final Card c : chosen) {
            if (!hand.contains(c)) {
                player.getGame().getAction().moveToHand(c, null);
            }
        }
        player.shuffle(null);
    }
}

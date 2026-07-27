package kr.konempty.pirotbe.tarot.domain

/**
 * 라이더-웨이트 78장 타로 덱.
 *
 * [id]는 프론트엔드가 사용하는 덱 인덱스(0~77)와 1:1로 일치한다.
 *  - 0~21  : 메이저 아르카나 (The Fool ~ The World)
 *  - 22~77 : 마이너 아르카나 (Wands -> Cups -> Swords -> Pentacles, 각 Ace~King 14장)
 */
enum class TarotCard(
    val id: Int,
    /** Gemini 프롬프트에 사용하는 정식 영문 카드명 */
    val cardName: String,
    val arcana: Arcana,
    val suit: Suit?,
    val rank: String?,
) {
    THE_FOOL(0, "The Fool", Arcana.MAJOR, null, null),
    THE_MAGICIAN(1, "The Magician", Arcana.MAJOR, null, null),
    THE_HIGH_PRIESTESS(2, "The High Priestess", Arcana.MAJOR, null, null),
    THE_EMPRESS(3, "The Empress", Arcana.MAJOR, null, null),
    THE_EMPEROR(4, "The Emperor", Arcana.MAJOR, null, null),
    THE_HIEROPHANT(5, "The Hierophant", Arcana.MAJOR, null, null),
    THE_LOVERS(6, "The Lovers", Arcana.MAJOR, null, null),
    THE_CHARIOT(7, "The Chariot", Arcana.MAJOR, null, null),
    STRENGTH(8, "Strength", Arcana.MAJOR, null, null),
    THE_HERMIT(9, "The Hermit", Arcana.MAJOR, null, null),
    WHEEL_OF_FORTUNE(10, "Wheel of Fortune", Arcana.MAJOR, null, null),
    JUSTICE(11, "Justice", Arcana.MAJOR, null, null),
    THE_HANGED_MAN(12, "The Hanged Man", Arcana.MAJOR, null, null),
    DEATH(13, "Death", Arcana.MAJOR, null, null),
    TEMPERANCE(14, "Temperance", Arcana.MAJOR, null, null),
    THE_DEVIL(15, "The Devil", Arcana.MAJOR, null, null),
    THE_TOWER(16, "The Tower", Arcana.MAJOR, null, null),
    THE_STAR(17, "The Star", Arcana.MAJOR, null, null),
    THE_MOON(18, "The Moon", Arcana.MAJOR, null, null),
    THE_SUN(19, "The Sun", Arcana.MAJOR, null, null),
    JUDGEMENT(20, "Judgement", Arcana.MAJOR, null, null),
    THE_WORLD(21, "The World", Arcana.MAJOR, null, null),
    ACE_OF_WANDS(22, "Ace of Wands", Arcana.MINOR, Suit.WANDS, "Ace"),
    TWO_OF_WANDS(23, "Two of Wands", Arcana.MINOR, Suit.WANDS, "Two"),
    THREE_OF_WANDS(24, "Three of Wands", Arcana.MINOR, Suit.WANDS, "Three"),
    FOUR_OF_WANDS(25, "Four of Wands", Arcana.MINOR, Suit.WANDS, "Four"),
    FIVE_OF_WANDS(26, "Five of Wands", Arcana.MINOR, Suit.WANDS, "Five"),
    SIX_OF_WANDS(27, "Six of Wands", Arcana.MINOR, Suit.WANDS, "Six"),
    SEVEN_OF_WANDS(28, "Seven of Wands", Arcana.MINOR, Suit.WANDS, "Seven"),
    EIGHT_OF_WANDS(29, "Eight of Wands", Arcana.MINOR, Suit.WANDS, "Eight"),
    NINE_OF_WANDS(30, "Nine of Wands", Arcana.MINOR, Suit.WANDS, "Nine"),
    TEN_OF_WANDS(31, "Ten of Wands", Arcana.MINOR, Suit.WANDS, "Ten"),
    PAGE_OF_WANDS(32, "Page of Wands", Arcana.MINOR, Suit.WANDS, "Page"),
    KNIGHT_OF_WANDS(33, "Knight of Wands", Arcana.MINOR, Suit.WANDS, "Knight"),
    QUEEN_OF_WANDS(34, "Queen of Wands", Arcana.MINOR, Suit.WANDS, "Queen"),
    KING_OF_WANDS(35, "King of Wands", Arcana.MINOR, Suit.WANDS, "King"),
    ACE_OF_CUPS(36, "Ace of Cups", Arcana.MINOR, Suit.CUPS, "Ace"),
    TWO_OF_CUPS(37, "Two of Cups", Arcana.MINOR, Suit.CUPS, "Two"),
    THREE_OF_CUPS(38, "Three of Cups", Arcana.MINOR, Suit.CUPS, "Three"),
    FOUR_OF_CUPS(39, "Four of Cups", Arcana.MINOR, Suit.CUPS, "Four"),
    FIVE_OF_CUPS(40, "Five of Cups", Arcana.MINOR, Suit.CUPS, "Five"),
    SIX_OF_CUPS(41, "Six of Cups", Arcana.MINOR, Suit.CUPS, "Six"),
    SEVEN_OF_CUPS(42, "Seven of Cups", Arcana.MINOR, Suit.CUPS, "Seven"),
    EIGHT_OF_CUPS(43, "Eight of Cups", Arcana.MINOR, Suit.CUPS, "Eight"),
    NINE_OF_CUPS(44, "Nine of Cups", Arcana.MINOR, Suit.CUPS, "Nine"),
    TEN_OF_CUPS(45, "Ten of Cups", Arcana.MINOR, Suit.CUPS, "Ten"),
    PAGE_OF_CUPS(46, "Page of Cups", Arcana.MINOR, Suit.CUPS, "Page"),
    KNIGHT_OF_CUPS(47, "Knight of Cups", Arcana.MINOR, Suit.CUPS, "Knight"),
    QUEEN_OF_CUPS(48, "Queen of Cups", Arcana.MINOR, Suit.CUPS, "Queen"),
    KING_OF_CUPS(49, "King of Cups", Arcana.MINOR, Suit.CUPS, "King"),
    ACE_OF_SWORDS(50, "Ace of Swords", Arcana.MINOR, Suit.SWORDS, "Ace"),
    TWO_OF_SWORDS(51, "Two of Swords", Arcana.MINOR, Suit.SWORDS, "Two"),
    THREE_OF_SWORDS(52, "Three of Swords", Arcana.MINOR, Suit.SWORDS, "Three"),
    FOUR_OF_SWORDS(53, "Four of Swords", Arcana.MINOR, Suit.SWORDS, "Four"),
    FIVE_OF_SWORDS(54, "Five of Swords", Arcana.MINOR, Suit.SWORDS, "Five"),
    SIX_OF_SWORDS(55, "Six of Swords", Arcana.MINOR, Suit.SWORDS, "Six"),
    SEVEN_OF_SWORDS(56, "Seven of Swords", Arcana.MINOR, Suit.SWORDS, "Seven"),
    EIGHT_OF_SWORDS(57, "Eight of Swords", Arcana.MINOR, Suit.SWORDS, "Eight"),
    NINE_OF_SWORDS(58, "Nine of Swords", Arcana.MINOR, Suit.SWORDS, "Nine"),
    TEN_OF_SWORDS(59, "Ten of Swords", Arcana.MINOR, Suit.SWORDS, "Ten"),
    PAGE_OF_SWORDS(60, "Page of Swords", Arcana.MINOR, Suit.SWORDS, "Page"),
    KNIGHT_OF_SWORDS(61, "Knight of Swords", Arcana.MINOR, Suit.SWORDS, "Knight"),
    QUEEN_OF_SWORDS(62, "Queen of Swords", Arcana.MINOR, Suit.SWORDS, "Queen"),
    KING_OF_SWORDS(63, "King of Swords", Arcana.MINOR, Suit.SWORDS, "King"),
    ACE_OF_PENTACLES(64, "Ace of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Ace"),
    TWO_OF_PENTACLES(65, "Two of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Two"),
    THREE_OF_PENTACLES(66, "Three of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Three"),
    FOUR_OF_PENTACLES(67, "Four of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Four"),
    FIVE_OF_PENTACLES(68, "Five of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Five"),
    SIX_OF_PENTACLES(69, "Six of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Six"),
    SEVEN_OF_PENTACLES(70, "Seven of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Seven"),
    EIGHT_OF_PENTACLES(71, "Eight of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Eight"),
    NINE_OF_PENTACLES(72, "Nine of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Nine"),
    TEN_OF_PENTACLES(73, "Ten of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Ten"),
    PAGE_OF_PENTACLES(74, "Page of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Page"),
    KNIGHT_OF_PENTACLES(75, "Knight of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Knight"),
    QUEEN_OF_PENTACLES(76, "Queen of Pentacles", Arcana.MINOR, Suit.PENTACLES, "Queen"),
    KING_OF_PENTACLES(77, "King of Pentacles", Arcana.MINOR, Suit.PENTACLES, "King"),
    ;

    companion object {
        private val BY_ID: Map<Int, TarotCard> = entries.associateBy { it.id }

        /** 덱 인덱스로 카드를 찾는다. 범위를 벗어나면 null. */
        fun findById(id: Int): TarotCard? = BY_ID[id]
    }
}

enum class Arcana { MAJOR, MINOR }

enum class Suit { WANDS, CUPS, SWORDS, PENTACLES }

from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.section import WD_SECTION
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.enum.style import WD_STYLE_TYPE
from docx.enum.text import WD_BREAK
from pathlib import Path

OUT = Path(__file__).parent / "SkillSwap_Project_Documentation_Pack_30_Pages.docx"

doc = Document()
sec = doc.sections[0]
sec.top_margin = Inches(0.7)
sec.bottom_margin = Inches(0.7)
sec.left_margin = Inches(0.75)
sec.right_margin = Inches(0.75)

styles = doc.styles
styles['Normal'].font.name = 'Aptos'
styles['Normal']._element.rPr.rFonts.set(qn('w:ascii'), 'Aptos')
styles['Normal'].font.size = Pt(10.5)
styles['Normal'].paragraph_format.space_after = Pt(6)
for name, size, color in [('Title', 24, '1F4E79'), ('Heading 1', 16, '1F4E79'), ('Heading 2', 13, '2F5597'), ('Heading 3', 11, '2F5597')]:
    st = styles[name]
    st.font.name = 'Aptos Display' if name == 'Title' else 'Aptos'
    st._element.rPr.rFonts.set(qn('w:ascii'), st.font.name)
    st.font.size = Pt(size)
    st.font.color.rgb = RGBColor.from_string(color)

mono = styles.add_style('Diagram Text', WD_STYLE_TYPE.PARAGRAPH)
mono.font.name = 'Consolas'
mono._element.rPr.rFonts.set(qn('w:ascii'), 'Consolas')
mono.font.size = Pt(8.5)
mono.paragraph_format.space_after = Pt(0)
mono.paragraph_format.space_before = Pt(0)

def shade(cell, fill):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:fill'), fill)
    tcPr.append(shd)

def set_repeat_table_header(row):
    trPr = row._tr.get_or_add_trPr()
    tblHeader = OxmlElement('w:tblHeader')
    tblHeader.set(qn('w:val'), 'true')
    trPr.append(tblHeader)

def add_table(headers, rows, widths=None):
    table = doc.add_table(rows=1, cols=len(headers))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.style = 'Table Grid'
    hdr = table.rows[0]
    set_repeat_table_header(hdr)
    for i, value in enumerate(headers):
        cell = hdr.cells[i]
        cell.text = value
        shade(cell, '1F4E79')
        for run in cell.paragraphs[0].runs:
            run.font.bold = True
            run.font.color.rgb = RGBColor(255, 255, 255)
        cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
    for row in rows:
        cells = table.add_row().cells
        for i, value in enumerate(row):
            cells[i].text = str(value)
            cells[i].vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
    if widths:
        for row in table.rows:
            for idx, width in enumerate(widths):
                row.cells[idx].width = Inches(width)
    doc.add_paragraph()
    return table

def title(text, subtitle=None):
    p = doc.add_paragraph(style='Title')
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.add_run(text)
    if subtitle:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r = p.add_run(subtitle)
        r.bold = True
        r.font.size = Pt(12)
        r.font.color.rgb = RGBColor.from_string('5B6573')

def h(text, level=1):
    doc.add_heading(text, level=level)

def p(text, bold_prefix=None):
    para = doc.add_paragraph()
    if bold_prefix and text.startswith(bold_prefix):
        para.add_run(bold_prefix).bold = True
        para.add_run(text[len(bold_prefix):])
    else:
        para.add_run(text)
    return para

def bullets(items):
    for item in items:
        doc.add_paragraph(item, style='List Bullet')

def diagram(lines):
    for line in lines.split('\n'):
        doc.add_paragraph(line, style='Diagram Text')
    doc.add_paragraph()

def page():
    doc.add_page_break()

header = sec.header.paragraphs[0]
header.text = 'SkillSwap Barter System  |  Project Documentation Pack'
header.alignment = WD_ALIGN_PARAGRAPH.RIGHT
header.runs[0].font.size = Pt(8)
header.runs[0].font.color.rgb = RGBColor.from_string('5B6573')
footer = sec.footer.paragraphs[0]
footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
footer.add_run('SkillSwap Barter System  |  Software Engineering Lab')
footer.runs[0].font.size = Pt(8)
footer.runs[0].font.color.rgb = RGBColor.from_string('5B6573')

# Cover
doc.add_paragraph('\n\n')
title('SkillSwap Barter System', 'Complete Software Engineering Documentation Pack')
doc.add_paragraph('\n')
intro = doc.add_paragraph()
intro.alignment = WD_ALIGN_PARAGRAPH.CENTER
intro.add_run('A Java Swing and MySQL application for matching people who exchange skills through direct barter.').italic = True
doc.add_paragraph('\n\n')
add_table(['Document Item', 'Details'], [
    ['Project', 'SkillSwap Barter System'],
    ['Prepared for', 'Software Engineering Lab'],
    ['Technology', 'Java, Swing, JDBC, MySQL'],
    ['Documentation scope', 'Requirements, analysis models, design models, and testing'],
    ['Prepared', 'November 2026'],
], [1.8, 4.8])
p('This pack consolidates the documents requested in the lab plan. It describes the SkillSwap system as a skill-barter platform with accounts, matching, proposals, private swap connections, chat, and two-party completion.')
page()

h('Contents')
contents = [
    '1  Software Requirements Specification', '2  Functional and Non Functional Requirements',
    '3  Decision Tables and Decision Tree', '4  DFD Context Diagram and Level 0',
    '5  DFD Level 1 and Level 2', '6  Use Case Diagram and Use Cases',
    '7  UML Class Diagram', '8  Sequence Diagram', '9  Activity Diagram',
    '10  Black Box Test Cases', '11  White Box Testing and Flow Graph',
    '12  Boundary Value and Equivalence Partition Testing', '13  Integration Testing',
]
for item in contents:
    doc.add_paragraph(item, style='List Number')
p('Diagrams use standard labelled entities, processes, data stores, and relationships. They are included as analysis and design artefacts for the project report.')
page()

h('1 Software Requirements Specification')
h('1.1 Purpose', 2)
p('SkillSwap helps registered members find complementary skills and propose a direct skill exchange. A member may offer one skill, request another, send a proposal to a peer, receive proposals in an inbox, and chat only after the recipient accepts the proposal.')
h('1.2 Scope', 2)
bullets([
    'Create and authenticate user accounts with profile, availability, exchange method, and a permanent public identifier.',
    'Find recommended matches by comparing offered and needed skills.',
    'Browse community profiles, search skills, and propose a barter exchange.',
    'Create an inbox proposal for the intended recipient.',
    'Create a private connection after acceptance, then support chat and shared Zoom meeting links.',
    'Close a connection and delete its chat after both participants confirm completion.',
])
h('1.3 Actors', 2)
add_table(['Actor', 'Description', 'Primary goals'], [
    ['Visitor', 'Person without an account', 'Register and sign in'],
    ['Registered member', 'Authenticated user of the system', 'Manage profile, find peers, propose swaps, chat, complete swaps'],
    ['MySQL database', 'Persistent data store', 'Store accounts, proposals, connections, and messages'],
], [1.4, 2.1, 3.1])
h('1.4 Assumptions and constraints', 2)
bullets([
    'The desktop client runs locally with Java Swing.',
    'The MySQL database is reachable when persistent multi-user data is required.',
    'A Zoom link is shared as a chat message; automated Zoom meeting creation is outside the project scope.',
    'Passwords are part of the existing prototype login design. A production version should store password hashes rather than plain text.',
])

h('2 Functional and Non Functional Requirements')
h('2.1 Functional requirements', 2)
add_table(['ID', 'Requirement'], [
    ['FR 01', 'The system shall allow a visitor to register with name, email, password, offered skill, needed skill, availability, and exchange method.'],
    ['FR 02', 'The system shall assign a unique permanent public identifier when an account is created.'],
    ['FR 03', 'The system shall authenticate a member with email and password.'],
    ['FR 04', 'The system shall display recommended and searchable peer profiles excluding the signed-in member.'],
    ['FR 05', 'The system shall allow a member to send an editable swap proposal to one selected peer.'],
    ['FR 06', 'The system shall show incoming proposals in the recipient inbox and permit accept or decline.'],
    ['FR 07', 'The system shall create one active private connection when an incoming proposal is accepted.'],
    ['FR 08', 'The system shall allow only connection participants to read and send messages in that connection.'],
    ['FR 09', 'The system shall allow either participant to confirm that a swap is complete.'],
    ['FR 10', 'The system shall close a connection and delete its messages only after both participants confirm completion.'],
], [0.75, 5.85])
h('2.2 Non functional requirements', 2)
add_table(['Category', 'Requirement'], [
    ['Usability', 'The main dashboard shall show matches, community skills, profile tools, inbox, and active connections in clearly named tabs.'],
    ['Performance', 'The desktop client should display local dashboard data within three seconds under normal database connectivity.'],
    ['Reliability', 'Failed database operations shall show a user-friendly error rather than reporting false success.'],
    ['Security', 'Database operations shall use parameterized SQL. Connection messages shall be visible only to the two participants.'],
    ['Privacy', 'Messages shall be removed when both participants complete the swap.'],
    ['Maintainability', 'UI, data access, models, and database utilities shall remain in separate packages.'],
    ['Portability', 'The application shall run on a Java-supported desktop environment with MySQL access.'],
], [1.35, 5.25])
page()

h('3 Decision Tables and Decision Tree')
h('3.1 Proposal response decision table', 2)
add_table(['Conditions and actions', 'Rule 1', 'Rule 2', 'Rule 3', 'Rule 4'], [
    ['Recipient owns proposal', 'Y', 'Y', 'Y', 'N'],
    ['Recipient selects Accept', 'Y', 'N', 'N', '-'],
    ['Recipient selects Decline', 'N', 'Y', 'N', '-'],
    ['Proposal is still pending', 'Y', 'Y', 'Y', '-'],
    ['Create active connection', 'X', '', '', ''],
    ['Remove proposal from inbox', 'X', 'X', '', ''],
    ['Keep proposal pending', '', '', 'X', ''],
    ['Reject operation and show error', '', '', '', 'X'],
], [2.55, 0.78, 0.78, 0.78, 0.78])
h('3.2 Swap completion decision table', 2)
add_table(['Conditions and actions', 'Rule 1', 'Rule 2', 'Rule 3', 'Rule 4'], [
    ['Current member confirms', 'Y', 'Y', 'N', 'N'],
    ['Other member already confirmed', 'Y', 'N', 'Y', 'N'],
    ['Mark current member complete', 'X', 'X', '', ''],
    ['Close connection', 'X', '', '', ''],
    ['Delete chat messages', 'X', '', '', ''],
    ['Show waiting for other member', '', 'X', '', ''],
    ['Leave connection active', '', 'X', 'X', 'X'],
], [2.55, 0.78, 0.78, 0.78, 0.78])
h('3.3 Decision tree for a received proposal', 2)
diagram('''Start\n  |\n  +-- Is the proposal addressed to the signed-in member? -- No --> Deny action\n  | Yes\n  +-- Choose a response\n       |\n       +-- Accept --> Create private connection --> Move to Connections tab\n       |\n       +-- Decline --> Remove proposal from inbox\n       |\n       +-- No response --> Keep proposal pending''')
page()

h('4 DFD Context Diagram and Level 0')
h('4.1 Context diagram', 2)
diagram('''+-------------------+       registration, login, profile, proposal, chat, completion       +------------------------+\n| Registered Member | ------------------------------------------------------------> | SkillSwap Barter System |\n|                   | <------------------------------------------------------------ |                        |\n+-------------------+       matches, inbox items, connection messages, status              +------------------------+\n                                                                                  |\n                                                                                  | account, proposal, connection, message data\n                                                                                  v\n                                                                       +------------------------+\n                                                                       |    MySQL Database      |\n                                                                       +------------------------+''')
h('4.2 Level 0 data flow diagram', 2)
diagram('''Member --> (1.0 Account Management) <--> [D1 Users]\nMember --> (2.0 Match and Profile Search) <--> [D1 Users]\nMember --> (3.0 Proposal Management) <--> [D2 Swap Proposals]\nMember --> (4.0 Connection and Chat) <--> [D3 Swap Connections]\n(4.0 Connection and Chat) <--> [D4 Swap Messages]\n(3.0 Proposal Management) --> (4.0 Connection and Chat) : accepted proposal''')
add_table(['Process', 'Inputs', 'Outputs', 'Data store'], [
    ['1.0 Account Management', 'Registration data, login data, profile edits', 'Account status, authenticated user profile', 'D1 Users'],
    ['2.0 Match and Profile Search', 'Search query, match request', 'Matches and peer profiles', 'D1 Users'],
    ['3.0 Proposal Management', 'Proposal message, accept or decline decision', 'Inbox proposal, acceptance result', 'D2 Swap Proposals'],
    ['4.0 Connection and Chat', 'Chat message, completion confirmation', 'Private messages, connection status', 'D3 Connections, D4 Messages'],
], [1.55, 1.8, 1.9, 1.25])
page()

h('5 DFD Level 1 and Level 2')
h('5.1 Level 1 DFD for proposal and connection management', 2)
diagram('''Member --> (3.1 Compose Proposal) --> [D2 Swap Proposals]\n[D1 Users] --> (3.2 Display Recipient Inbox) --> Recipient\nRecipient --> (3.3 Accept or Decline)\n(3.3 Accept) --> [D3 Swap Connections]\n(3.3 Decline) --> [D2 Swap Proposals]\n[D3 Swap Connections] --> (4.1 Authorize Connection)\nMember --> (4.2 Send Message) --> [D4 Swap Messages]\n[D4 Swap Messages] --> (4.3 Read Chat) --> Member\nMember --> (4.4 Confirm Completion) --> [D3 Swap Connections]\n(4.4 Both Complete) --> (4.5 Delete Chat) --> [D4 Swap Messages]''')
h('5.2 Level 2 DFD for completion confirmation', 2)
diagram('''Member --> (4.4.1 Validate Connection Participant) <-- [D3 Swap Connections]\n(4.4.1 Valid) --> (4.4.2 Record Member Confirmation) --> [D3 Swap Connections]\n[D3 Swap Connections] --> (4.4.3 Check Both Confirmations)\n(4.4.3 No) --> Show waiting status --> Member\n(4.4.3 Yes) --> (4.4.4 Close Connection) --> [D3 Swap Connections]\n(4.4.4) --> (4.4.5 Delete Messages) --> [D4 Swap Messages]\n(4.4.5) --> Show completed status --> Member''')
h('5.3 Data dictionary', 2)
add_table(['Store', 'Key fields', 'Purpose'], [
    ['D1 Users', 'id, public_id, email, skills, password', 'Member identity and profile'],
    ['D2 Swap Proposals', 'id, sender_user_id, recipient_user_id, message, created_at', 'Pending barter requests'],
    ['D3 Swap Connections', 'id, proposal_id, participants, status, confirmations', 'Accepted private barter relationship'],
    ['D4 Swap Messages', 'id, connection_id, sender_user_id, message, sent_at', 'Private chat data while connection is active'],
], [1.35, 3.0, 2.15])
page()

h('6 Use Case Diagram and Use Cases')
h('6.1 Use case diagram', 2)
diagram('''                    +------------------------------------------------------+\n                    |                SkillSwap Barter System                |\nVisitor ------------| (Create Account)     (Sign In)                         |\nMember -------------| (Manage Profile)     (Browse Skills)                  |\nMember -------------| (View Matches)       (Send Swap Proposal)             |\nMember -------------| (Review Inbox)       (Accept or Decline Proposal)     |\nMember -------------| (Open Private Chat)  (Share Zoom Link)                |\nMember -------------| (Confirm Completion) (Delete Chat After Both Confirm) |\n                    +------------------------------------------------------+''')
h('6.2 Main use cases', 2)
add_table(['Use case', 'Precondition', 'Main flow', 'Postcondition'], [
    ['Register account', 'Visitor is not signed in', 'Enter valid profile details and submit', 'New user and permanent public ID are stored'],
    ['Send proposal', 'Member sees a peer profile', 'Write message and send to selected peer', 'Proposal appears in recipient inbox'],
    ['Accept proposal', 'Recipient has a pending proposal', 'Select Accept Swap', 'Private connection becomes active'],
    ['Private chat', 'Active connection exists', 'Open chat and send text or Zoom link', 'Message is visible to both participants'],
    ['Complete swap', 'Active connection exists', 'Each participant confirms independently', 'After both confirm, connection closes and chat is deleted'],
], [1.3, 1.45, 2.6, 1.3])
page()

h('7 UML Class Diagram')
h('7.1 Main class model', 2)
diagram('''+-------------------+        +--------------------+        +-------------------------+\n| User              |        | UserDAO            |        | DBConnection            |\n| -id               |<-------| +insertUser()      |------->| +getConnection()        |\n| -publicId         |        | +getMatchesForUser |        +-------------------------+\n| -name, -email     |        | +searchUsers()     |\n| -skills           |        +--------------------+\n+-------------------+\n          ^\n          | participants\n+-------------------+        +-----------------------+       +-------------------+\n| SwapProposal      |------->| SwapProposalDAO       |------>| SwapConnection    |\n| -id               |        | +sendProposal()       |       | -id, -status      |\n| -senderName       |        | +getInbox()           |       | -confirmations    |\n| -message          |        | +acceptProposal()     |       +-------------------+\n+-------------------+        | +sendMessage()        |                 |\n                             | +confirmCompletion()  |                 | owns\n                             +-----------------------+                 v\n                                                               +-------------------+\n                                                               | SwapMessage       |\n                                                               | -id, -message     |\n                                                               | -senderName       |\n                                                               +-------------------+''')
h('7.2 Class responsibilities', 2)
add_table(['Class', 'Responsibility'], [
    ['User', 'Represents a registered member and profile data.'],
    ['UserDAO', 'Reads, writes, searches, and matches user data.'],
    ['SwapProposal', 'Represents an incoming proposal shown in an inbox.'],
    ['SwapProposalDAO', 'Persists proposals, active connections, messages, and completion status.'],
    ['SwapConnection', 'Represents an accepted proposal between two members.'],
    ['SwapMessage', 'Represents a message in a private active connection.'],
    ['Dashboard', 'Provides matches, inbox, connection list, and chat user interface.'],
], [1.7, 4.85])
page()

h('8 Sequence Diagram')
h('8.1 Accept proposal and start chat', 2)
diagram('''Sender          SkillSwap UI        Proposal DAO        Database        Recipient\n  | Send proposal     |                  |                |                |\n  |------------------>| saveProposal()   |                |                |\n  |                   |----------------->| INSERT proposal |                |\n  |                   |                  |--------------->|                |\n  |                   |<-----------------| success        |                |\n  |                   |                                             sees inbox|\n  |                   |<--------------------------------------------------|\n  |                   | acceptProposal() |                |                |\n  |                   |----------------->| INSERT connection               |\n  |                   |                  |--------------->|                |\n  |<------------------| connection active|                |--------------->|\n  | Open chat         |                  |                |                |\n  |------------------>| sendMessage()    |                |                |\n  |                   |----------------->| INSERT message |                |\n  |                   |                  |--------------->|                |''')
h('8.2 Two party completion sequence', 2)
diagram('''Member A       System                 Member B\n  | Confirm complete |                       |\n  |----------------->| record A confirmation |\n  |<-----------------| waiting for B         |\n  |                                          | Confirm complete\n  |                                          |--------------->|\n  |                  | record B confirmation |\n  |                  | both confirmed        |\n  |                  | delete messages       |\n  |<-----------------| connection closed     |--------------->|''')
page()

h('9 Activity Diagram')
h('9.1 Swap activity flow', 2)
diagram('''[Start]\n   |\n[Sign in]\n   |\n[Browse matches or community skills]\n   |\n[Select peer and write proposal]\n   |\n[Send proposal] --> [Recipient inbox]\n                         |\n                    {Accept?}\n                   /          \\\n              [No]            [Yes]\n               |                 |\n            [End]      [Create active connection]\n                                  |\n                    [Private chat and Zoom link sharing]\n                                  |\n                    [Member A confirms completion]\n                                  |\n                    {Member B confirmed?}\n                          /             \\\n                       [No]             [Yes]\n                        |                  |\n          [Wait with chat active]   [Delete messages]\n                                            |\n                                 [Close connection]\n                                            |\n                                          [End]''')
h('9.2 Completion state transitions', 2)
add_table(['Current state', 'Event', 'Next state'], [
    ['Pending proposal', 'Recipient accepts', 'Active connection'],
    ['Pending proposal', 'Recipient declines', 'Closed proposal'],
    ['Active connection', 'One member confirms', 'Awaiting other confirmation'],
    ['Awaiting other confirmation', 'Other member confirms', 'Completed and chat deleted'],
], [2.0, 2.3, 2.25])
page()

h('10 Black Box Test Case Design')
p('The following tests validate externally observable behaviour without considering the code structure.')
add_table(['ID', 'Test condition', 'Input or action', 'Expected result'], [
    ['BB 01', 'Registration succeeds', 'Valid required registration fields', 'Account is created and permanent public ID is assigned'],
    ['BB 02', 'Registration rejects missing data', 'Blank name', 'User sees required-fields validation message'],
    ['BB 03', 'Registration rejects malformed email', 'name@invalid', 'User sees email format validation message'],
    ['BB 04', 'Login succeeds', 'Registered email and correct password', 'Dashboard opens for that account'],
    ['BB 05', 'Login rejects invalid password', 'Registered email and wrong password', 'User remains on sign-in screen with error'],
    ['BB 06', 'Proposal reaches inbox', 'Member sends proposal to valid peer', 'Recipient sees proposal after refresh'],
    ['BB 07', 'Recipient accepts proposal', 'Select Accept Swap', 'Both users can see active connection'],
    ['BB 08', 'Recipient declines proposal', 'Select Decline', 'Proposal disappears and no connection is made'],
    ['BB 09', 'Private chat sends text', 'Send message from an active connection', 'Other participant sees the message'],
    ['BB 10', 'Zoom link is shareable', 'Paste valid Zoom URL in chat', 'URL is retained as a chat message'],
    ['BB 11', 'First completion does not delete chat', 'Only one participant confirms', 'Connection stays active and chat remains'],
    ['BB 12', 'Both confirmations delete chat', 'Second participant confirms', 'Connection closes and messages cannot be read'],
], [0.6, 1.5, 2.2, 2.25])
page()

h('11 White Box Testing and Flow Graph')
h('11.1 Unit selected', 2)
p('The completion-confirmation operation is selected because it contains authorization, branching, database update, and deletion paths.')
h('11.2 Flow graph', 2)
diagram('''(1 Start) --> (2 Find active connection and verify participant)\n                     | valid                    | invalid\n                     v                          v\n              (3 Record confirmation)       (9 Return false)\n                     |\n                     v\n              (4 Are both confirmed?)\n                 | Yes              | No\n                 v                  v\n       (5 Delete connection chat)  (8 Commit and return true)\n                 |\n                 v\n       (6 Mark connection completed)\n                 |\n                 v\n       (8 Commit and return true)''')
h('11.3 Basis paths', 2)
add_table(['Path', 'Description', 'Expected outcome'], [
    ['P1: 1-2 invalid-9', 'User is not a participant or connection is closed', 'Operation fails without updates'],
    ['P2: 1-2-3-4 No-8', 'First valid participant confirms', 'Confirmation saved and chat retained'],
    ['P3: 1-2-3-4 Yes-5-6-8', 'Second valid participant confirms', 'Chat deleted and connection completed'],
], [1.35, 3.1, 1.9])
p('Cyclomatic complexity is 3 because the flow has two decision outcomes: authorization validity and whether both confirmations are present. The three basis paths above provide branch coverage for the main decisions.')
page()

h('12 Boundary Value and Equivalence Partition Testing')
h('12.1 Equivalence partitions', 2)
add_table(['Input', 'Valid partition', 'Invalid partition', 'Representative values'], [
    ['Name', 'Non-empty name', 'Empty or whitespace only', 'Aarav, empty'],
    ['Email', 'Address with local part, @, domain', 'Missing @, missing domain, empty', 'a@b.com, a@, empty'],
    ['Password', 'Length at least 4', 'Length 0 to 3', 'pass, abc'],
    ['Proposal message', 'Non-empty text', 'Empty or whitespace only', 'Lets exchange skills, empty'],
    ['Connection member', 'Sender or recipient ID', 'Unrelated member ID', 'participant ID, other user ID'],
], [1.35, 2.0, 2.0, 1.0])
h('12.2 Boundary value tests', 2)
add_table(['Test ID', 'Field', 'Boundary inputs', 'Expected result'], [
    ['BV 01', 'Password length', '3 characters', 'Rejected'],
    ['BV 02', 'Password length', '4 characters', 'Accepted if other fields are valid'],
    ['BV 03', 'Name length', '0 characters', 'Rejected'],
    ['BV 04', 'Name length', '1 character', 'Accepted if other fields are valid'],
    ['BV 05', 'Proposal message', '0 characters', 'Do not submit; prompt user to enter text'],
    ['BV 06', 'Proposal message', '1 character', 'Allow submission'],
], [0.75, 1.5, 2.2, 2.0])
page()

h('13 Mini Project Integration and Testing')
h('13.1 Integration plan', 2)
add_table(['Stage', 'Integrated components', 'Verification'], [
    ['1', 'Registration form, User, UserDAO, users table', 'Create account and verify permanent public ID is persisted'],
    ['2', 'Login form, UserDAO, Dashboard', 'Sign in with created account and load member profile'],
    ['3', 'Dashboard, matching search, users table', 'Search peers and display compatible skills'],
    ['4', 'Proposal dialog, SwapProposalDAO, swap_proposals table', 'Send proposal and view it in recipient inbox'],
    ['5', 'Inbox, proposal acceptance, swap_connections table', 'Accept proposal and confirm both accounts see connection'],
    ['6', 'Chat UI, SwapProposalDAO, swap_messages table', 'Exchange messages and a Zoom link between participants'],
    ['7', 'Completion controls, connection and message tables', 'Confirm from both accounts and verify chat deletion'],
], [0.55, 3.2, 2.7])
h('13.2 Integration test scenario', 2)
add_table(['Step', 'Member A', 'Member B', 'Expected system state'], [
    ['1', 'Registers and signs in', 'Registers and signs in', 'Two permanent accounts exist'],
    ['2', 'Sends a proposal', 'Opens Inbox', 'Proposal is pending for B'],
    ['3', 'Waits for response', 'Accepts proposal', 'One active connection exists'],
    ['4', 'Sends message and Zoom link', 'Reads message and replies', 'Messages are visible only in the connection'],
    ['5', 'Confirms completion', 'Continues until ready', 'Connection remains active; chat retained'],
    ['6', 'Receives closed status', 'Confirms completion', 'Connection is closed and messages are deleted'],
], [0.55, 1.9, 1.9, 2.05])
h('13.3 Acceptance criteria', 2)
bullets([
    'A unique permanent ID remains the same for an account after sign-in.',
    'A proposal is visible only to the selected recipient before a response.',
    'An accepted proposal creates a connection for exactly the two participants.',
    'Only the participants can read or send messages in an active connection.',
    'The connection does not close after only one completion confirmation.',
    'After the second confirmation, connection messages are deleted and further chat is blocked.',
])

page()
h('Appendix A Project Glossary')
add_table(['Term', 'Meaning'], [
    ['Skill offered', 'A skill a member is prepared to teach or share.'],
    ['Skill needed', 'A skill the member wants to learn through barter.'],
    ['Match', 'A community member whose skills complement another member profile.'],
    ['Swap proposal', 'An invitation sent from one member to another to exchange skills.'],
    ['Public ID', 'Permanent unique identifier generated for an account.'],
    ['Connection', 'Private relationship created after a proposal is accepted.'],
], [1.55, 4.85])
p('These terms are used consistently in requirements, diagrams, and test cases throughout this pack.')

page()
h('Appendix B Requirements Traceability Matrix')
add_table(['Requirement', 'Design component', 'Test cases'], [
    ['FR 01 and FR 02', 'UserRegistrationForm, UserDAO, users table', 'BB 01 to BB 03, BV 01 to BV 04'],
    ['FR 03', 'LoginForm, UserDAO', 'BB 04 and BB 05'],
    ['FR 04', 'Dashboard, UserDAO matching and search', 'Integration Stage 3'],
    ['FR 05 and FR 06', 'Dashboard Inbox, SwapProposalDAO', 'BB 06 to BB 08'],
    ['FR 07 and FR 08', 'Connections tab, SwapProposalDAO', 'BB 07, BB 09, BB 10'],
    ['FR 09 and FR 10', 'Completion controls, connection and message tables', 'BB 11, BB 12, P2, P3'],
], [1.25, 3.2, 1.95])

page()
h('Appendix C User Interface Navigation')
diagram('''Login Screen\n  |\n  +-- Sign In --> Dashboard\n  |                 |\n  |                 +-- Smart Barter Matches --> Select peer --> Propose Swap\n  |                 +-- Explore Community Skills --> Search --> Propose Swap\n  |                 +-- My Profile and Skills --> Edit --> Save\n  |                 +-- Inbox --> Accept or Decline\n  |                 +-- Connections --> Open Chat --> Send message or Zoom link\n  |                                      |\n  |                                      +-- Confirm Complete\n  |\n  +-- Create Account --> Registration Form --> Sign In''')
p('The navigation map supports usability testing by identifying the normal user path to each feature.')

page()
h('Appendix D Account and Profile Validation Rules')
add_table(['Field', 'Validation rule', 'Failure message or action'], [
    ['Name', 'Required after trimming spaces', 'Ask the user to enter a name'],
    ['Email', 'Required and must follow the configured email pattern', 'Ask for a valid email address'],
    ['Password', 'Required and at least four characters', 'Ask for a password of four or more characters'],
    ['Confirm password', 'Must equal the password', 'Ask the user to recheck passwords'],
    ['Skills', 'Offered and needed skills are both required', 'Ask the user to complete both skills'],
    ['Public ID', 'Generated by the system and unique', 'Do not allow user replacement during registration'],
], [1.35, 3.0, 2.05])

page()
h('Appendix E Proposal Rules')
add_table(['Rule ID', 'Business rule'], [
    ['PR 01', 'A signed-in member can create a proposal only after selecting a peer profile.'],
    ['PR 02', 'A proposal stores sender, recipient, message, and creation time.'],
    ['PR 03', 'Only the proposal recipient can accept or decline that proposal.'],
    ['PR 04', 'Accepting a proposal creates a private active connection.'],
    ['PR 05', 'Declining a proposal removes it from the recipient inbox and does not create a connection.'],
    ['PR 06', 'An accepted proposal no longer appears as a pending inbox item.'],
], [0.9, 5.5])

page()
h('Appendix F Private Connection and Chat Rules')
add_table(['Rule ID', 'Business rule'], [
    ['CR 01', 'A connection has exactly two participants: the proposal sender and recipient.'],
    ['CR 02', 'A member must be a connection participant to open its chat or send a message.'],
    ['CR 03', 'Text messages and pasted meeting links are handled as connection messages.'],
    ['CR 04', 'A connection is active until both participants confirm completion.'],
    ['CR 05', 'After completion, the chat is no longer available and stored messages are deleted.'],
    ['CR 06', 'A closed connection does not permit new messages or completion changes.'],
], [0.9, 5.5])

page()
h('Appendix G Logical Database Design')
add_table(['Table', 'Primary key', 'Important foreign keys', 'Purpose'], [
    ['users', 'id', 'None', 'Account and profile information'],
    ['swap_proposals', 'id', 'sender_user_id, recipient_user_id', 'Pending swap invitations'],
    ['swap_connections', 'id', 'proposal_id, sender_user_id, recipient_user_id', 'Accepted private exchanges and completion state'],
    ['swap_messages', 'id', 'connection_id, sender_user_id', 'Private messages while a connection is active'],
], [1.4, 0.9, 2.55, 1.55])
p('Foreign keys provide a direct relationship between an account, its proposals, its accepted connections, and messages inside those connections.')

page()
h('Appendix H Test Data Set')
add_table(['Data set', 'Account A', 'Account B', 'Expected use'], [
    ['T1 reciprocal pair', 'Offers Web Development; needs Java', 'Offers Java; needs Web Development', 'Match, proposal, acceptance, and chat'],
    ['T2 non reciprocal pair', 'Offers Guitar; needs Spanish', 'Offers Java; needs HTML', 'Search and no direct reciprocal match'],
    ['T3 invalid login', 'Known email; wrong password', 'Not applicable', 'Authentication failure'],
    ['T4 completion pair', 'Active connection; confirmation pending', 'Same active connection', 'Two-stage completion and deletion'],
], [1.25, 2.0, 2.0, 1.3])

page()
h('Appendix I Negative Test Checklist')
bullets([
    'Attempt sign-in with a correct email and incorrect password.',
    'Attempt registration with a duplicate email address.',
    'Attempt to submit a proposal with an empty message.',
    'Attempt to accept the same proposal after it has already been accepted.',
    'Attempt to open a connection belonging to two different members.',
    'Attempt to send a message after the connection has been completed.',
    'Attempt to complete a connection as a member who is not a participant.',
])
p('Each test should return a safe validation message or refuse the operation without changing unrelated database data.')

page()
h('Appendix J Test Coverage Summary')
add_table(['Test level', 'Main focus', 'Evidence'], [
    ['Unit and white box', 'Completion confirmation branches', 'Flow graph, basis paths, cyclomatic complexity'],
    ['Black box', 'Visible functional behaviour', 'Twelve functional cases'],
    ['Input validation', 'Equivalence classes and boundaries', 'Password, name, email, proposal-message tests'],
    ['Integration', 'Forms, DAOs, tables, and cross-account workflow', 'Seven staged integration checks'],
    ['Acceptance', 'End-to-end skill exchange', 'Two-member completion scenario'],
], [1.4, 3.4, 1.75])

page()
h('Appendix K Deployment Checklist')
add_table(['Check', 'Expected state'], [
    ['Java runtime', 'A compatible Java runtime is installed on the desktop.'],
    ['MySQL access', 'Connection details are configured and database is reachable.'],
    ['Schema', 'users, swap_proposals, swap_connections, and swap_messages are available.'],
    ['Application build', 'Latest Java source is compiled before launch.'],
    ['Smoke test', 'Registration, login, proposal, acceptance, and chat flow succeed.'],
], [1.75, 4.8])

page()
h('Appendix L User Guide Summary')
add_table(['Task', 'Steps'], [
    ['Create an account', 'Open registration, complete the required fields, submit, and retain the displayed permanent ID.'],
    ['Find a partner', 'Sign in, open Matches or Explore Community Skills, then select a suitable peer.'],
    ['Propose a swap', 'Select Propose Swap, edit the message, and send it to the peer inbox.'],
    ['Start chatting', 'Open Inbox, accept a proposal, then use Connections to open private chat.'],
    ['Finish a swap', 'Each participant selects Confirm Complete. The chat is deleted only after both confirmations.'],
], [1.55, 5.0])

page()
h('Appendix M Future Enhancements')
bullets([
    'Add password hashing and account recovery for stronger production security.',
    'Add optional notifications for a new proposal, chat message, or completion confirmation.',
    'Integrate a meeting provider API to create Zoom links automatically after a connection is accepted.',
    'Allow members to rate completed skill exchanges while retaining privacy controls.',
    'Add moderation, reporting, and account blocking tools for a wider community deployment.',
])

page()
h('Appendix N Review Checklist')
add_table(['Review area', 'Checklist question', 'Status for submission'], [
    ['Requirements', 'Are scope, actors, functional, and non-functional requirements documented?', 'Included in Sections 1 and 2'],
    ['Analysis', 'Are decision models and DFD levels included?', 'Included in Sections 3 to 5'],
    ['Design', 'Are use case, class, sequence, and activity models included?', 'Included in Sections 6 to 9'],
    ['Testing', 'Are black-box, white-box, BVA, equivalence, and integration tests included?', 'Included in Sections 10 to 13'],
    ['Traceability', 'Can requirements be linked to design and tests?', 'Included in Appendix B'],
], [1.35, 3.45, 1.9])

page()
h('Appendix O Submission Summary')
p('The submission package documents SkillSwap from requirement definition through testing. The key user journey is represented consistently across the models: an account is registered, a skill match is found, a proposal is sent and accepted, a private connection is used for communication, and both members confirm completion before chat data is removed.')
add_table(['Artefact group', 'Documents included'], [
    ['Requirements and analysis', 'SRS, functional and non-functional requirements, decision table, decision tree, DFD context, DFD Level 0, DFD Level 1, DFD Level 2'],
    ['Design', 'Use case diagram, class diagram, sequence diagram, activity diagram, data dictionary'],
    ['Testing', 'Black-box cases, white-box flow graph, basis paths, equivalence partitions, boundary values, integration plan'],
], [1.65, 5.05])

page()
h('Conclusion')
p('This documentation pack defines the requirements, analysis models, design models, and test coverage for SkillSwap. The core workflow is a controlled skill exchange: discover peers, send a proposal, accept into a private connection, communicate, and close the connection only when both members confirm completion.')

doc.save(OUT)
print(OUT)

-----------------------------------------------------------------------------------------
--
-- main.lua
--
-----------------------------------------------------------------------------------------

-- Your code here
display.setStatusBar( display.HiddenStatusBar )
local widget = require('widget')

local answers = {}
answers[1] = { name="test", phone = "test123" }
local function printanswers()
  local t = { }
  for k, v in ipairs(answers) do
    t[#t+1] = tostring(v)
  end
    grp = display.newText(table.concat(t, "\n"),display.contentCenterX,200 + (50),native.systemFont,20)
end

local title = display.newText("Enter Your Queston", display.contentCenterX, 00, native.systemFont, 16)
local question_text = display.newText("", display.contentCenterX, 75, native.systemFont, 16)

local navBarHeight = 60
local tabBarHeight = 50
local myList = widget.newTableView {
  top = navBarHeight,
  width = display.contentWidth,
  height = display.contentHeight - navBarHeight - tabBarHeight,
  onRowRender = onRowRender,
  onRowTouch = onRowTouch,
  listener = scrollListener
}

local myData = {}
myData[1] = { name="Fred",    phone="555-555-1234" }
myData[2] = { name="Barney",  phone="555-555-1235" }
myData[3] = { name="Wilma",   phone="555-555-1236" }
myData[4] = { name="Betty",   phone="555-555-1237" }
myData[5] = { name="Pebbles", phone="555-555-1238" }
myData[6] = { name="BamBam",  phone="555-555-1239" }
myData[7] = { name="Dino",    phone="555-555-1240" }

for i = 1, #myData do
  myList:insertRow{
    rowHeight = 60,
    isCategory = false,
    rowColor = { 1, 1, 1 },
    lineColor = { 0.90, 0.90, 0.90 },
    params = {
      myData[i].name,
      phone = myData[i].phone
    }
  }
end

local function onRowRender( event )
  local row = event.row
  local id = row.index
  local params = event.row.params

  row.bg = display.newRect( 0, 0, display.contentWidth, 60 )
  row.bg.anchorX = 0
  row.bg.anchorY = 0
  row.bg:setFillColor( 1, 1, 1 )
  row:insert( row.bg )

  if ( event.row.params ) then
    row.nameText = display.newText( row, myData[id].name, 12, 0, native.systemFontBold, 18 )
    row.nameText.anchorX = 0
    row.nameText.anchorY = 0.5
    row.nameText:setFillColor( 0 )
    row.nameText.y = 20
    row.nameText.x = 42

    row.phoneText = display.newText( myData[id].phone, 12, 0, native.systemFont, 18 )
    row.phoneText.anchorX = 0
    row.phoneText.anchorY = 0.5
    row.phoneText:setFillColor( 0.5 )
    row.phoneText.y = 40
    row.phoneText.x = 42

    row.rightArrow = display.newImageRect( "rightarrow.png", 15 , 40, 40 )
    row.rightArrow.x = display.contentWidth - 20
    row.rightArrow.y = row.height / 2

    row:insert( row.nameText )
    row:insert( row.phoneText )
    myNewText = display.newText("test", 12, 20, native.systemFont, 18)
    row:insert( row.myNewText)
    --row:insert( row.rightArrow )
  end
  return true
end

local function onQuestionSubmit( event )
  if event.phase == "ended" then
    title.text = questionField.text
    display.remove(questionField)
  else
      title.text = "No Question yet"
  end
  return true
end
local function onAnswerSubmit( event )
  if event.phase == "ended" then
    table.insert(answers, answerField.text)
    if answers[answerField.text] == nil then
      answers[answerField.text] = 0
    else
      answers[answerField.text] = answers[answerField.text] + 1
    end
    printanswers()
  end
end

local function reloadTable( event )
  myList:deleteAllRows()
end

local reloadBar = display.newRect( display.contentCenterX, display.topStatusBarContentHeight*0.5, display.contentWidth, display.topStatusBarContentHeight )
reloadBar.isVisible = false
reloadBar.isHitTestable = true
reloadBar:addEventListener( "tap", reloadTable )


local q_submit_btn = widget.newButton
{
  left = display.contentCenterX - 100,
  top = 75,
  id = "submit_btn",
  label = "Submit",
  onEvent = onQuestionSubmit
}
local a_submit_btn = widget.newButton
{
  left = display.contentCenterX - 100,
  top = 250,
  id = "a_submit_btn",
  label = "Submit",
  onEvent = onAnswerSubmit
}

local function onUsername( event )
    if ( "began" == event.phase ) then
        -- This is the "keyboard appearing" event.
        -- In some cases you may want to adjust the interface while the keyboard is open.
 
    elseif ( "submitted" == event.phase ) then
        -- Automatically tab to password field if user clicks "Return" on virtual keyboard.
        native.setKeyboardFocus( passwordField )
    end
end
  
local function onPassword( event )
    -- Hide keyboard when the user clicks "Return" in this field
    if ( "submitted" == event.phase ) then
        native.setKeyboardFocus( nil )
    end
end
  
questionField = native.newTextField( display.contentCenterX, 50, 220, 36 )
questionField.font = native.newFont( native.systemFontBold, 24 )
questionField.text = ""
questionField:setTextColor( 0.4, 0.4, 0.8 )
questionField:addEventListener( "userInput", onUsername )
 
answerField = native.newTextField( display.contentCenterX, 210, 220, 36 )
answerField.font = native.newFont( native.systemFontBold, 24 )
answerField.text = ""
answerField.isSecure = true
answerField:setTextColor( 0.4, 0.4, 0.8 )
answerField:addEventListener( "userInput", onPassword )


display.remove(myList)